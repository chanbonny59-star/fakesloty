package pl.gaziqfr.fakeslots;

import com.destroystokyo.paper.event.server.PaperServerListPingEvent;
import org.bukkit.ChatColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandSender;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.plugin.java.JavaPlugin;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class FakeSlots extends JavaPlugin implements Listener {
    private volatile long lastMotdRotation;
    private volatile int motdFrame;
    private volatile int displayedOnline;

    @Override
    public void onEnable() {
        saveDefaultConfig();
        getServer().getPluginManager().registerEvents(this, this);
        lastMotdRotation = System.currentTimeMillis();
        refreshDisplayedOnline();
        getLogger().info("FakeSlots enabled.");
    }

    @EventHandler
    public void onServerListPing(PaperServerListPingEvent event) {
        FileConfiguration cfg = getConfig();

        if (cfg.getBoolean("player-count.enabled", true)) {
            int max = Math.max(1, cfg.getInt("player-count.max-slots", 200));
            int online = Math.min(displayedOnline, max);
            event.setHidePlayers(false);
            event.setNumPlayers(online);
            event.setMaxPlayers(max);
            applyFakeSample(event, cfg);
        }

        if (cfg.getBoolean("motd.enabled", true)) {
            String motd = getCurrentMotd(cfg);
            if (motd != null) {
                event.setMotd(ChatColor.translateAlternateColorCodes('&', motd));
            }
        }
    }

    private void applyFakeSample(PaperServerListPingEvent event, FileConfiguration cfg) {
        if (!cfg.getBoolean("player-count.sample-names.enabled", true)) {
            event.getListedPlayers().clear();
            return;
        }

        List<String> names = cfg.getStringList("player-count.sample-names.names");
        List<PaperServerListPingEvent.ListedPlayerInfo> sample = event.getListedPlayers();
        sample.clear();

        for (String rawName : names) {
            if (sample.size() >= 12) break;
            String name = ChatColor.stripColor(ChatColor.translateAlternateColorCodes('&', rawName));
            if (name == null || name.isBlank()) continue;
            name = name.length() > 16 ? name.substring(0, 16) : name;
            UUID id = UUID.nameUUIDFromBytes(("FakeSlots:" + name).getBytes(StandardCharsets.UTF_8));
            sample.add(new PaperServerListPingEvent.ListedPlayerInfo(name, id));
        }
    }

    private void refreshDisplayedOnline() {
        displayedOnline = getDisplayedOnline(getConfig());
    }

    private int getDisplayedOnline(FileConfiguration cfg) {
        if ("fixed".equalsIgnoreCase(cfg.getString("player-count.mode", "random"))) {
            return Math.max(0, cfg.getInt("player-count.value", 42));
        }
        int min = Math.max(0, cfg.getInt("player-count.min", 35));
        int max = Math.max(0, cfg.getInt("player-count.max", 58));
        if (max < min) {
            int swap = min;
            min = max;
            max = swap;
        }
        return ThreadLocalRandom.current().nextInt(min, max + 1);
    }

    private String getCurrentMotd(FileConfiguration cfg) {
        List<String> frames = cfg.getStringList("motd.frames");
        if (frames.isEmpty()) return null;

        long interval = Math.max(1, cfg.getLong("motd.interval-seconds", 5)) * 1000L;
        long now = System.currentTimeMillis();
        if (now - lastMotdRotation >= interval) {
            synchronized (this) {
                if (now - lastMotdRotation >= interval) {
                    motdFrame = (motdFrame + 1) % frames.size();
                    lastMotdRotation = now;
                }
            }
        }
        return frames.get(Math.floorMod(motdFrame, frames.size()));
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!command.getName().equalsIgnoreCase("fakeslots")) return false;
        if (!sender.hasPermission("fakeslots.admin")) {
            sender.sendMessage(ChatColor.RED + "Nie masz uprawnien.");
            return true;
        }
        if (args.length == 1 && args[0].equalsIgnoreCase("reload")) {
            reloadConfig();
            refreshDisplayedOnline();
            motdFrame = 0;
            lastMotdRotation = System.currentTimeMillis();
            sender.sendMessage(ChatColor.GREEN + "FakeSlots: konfiguracja przeladowana.");
            return true;
        }
        sender.sendMessage(ChatColor.YELLOW + "Uzycie: /fakeslots reload");
        return true;
    }
}
