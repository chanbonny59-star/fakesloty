# FakeSlots

Paper 1.21.4+ plugin (Java 21) for custom server-list counts, MOTD and visual fake players in TAB.

## Features
- Fixed or randomized displayed online count (one consistent value for all server-list pings until reload/restart).
- Custom displayed maximum slots.
- Fake sample names shown when hovering the player count.
- Visual fake player entries in the in-game TAB list (ProtocolLib packets; no real connections or entities).
- Rotating MOTD frames with legacy `&` colors.
- `/fakeslots reload` command.

## Dependencies
- Paper 1.21.4+
- Java 21
- ProtocolLib 5.4.0 (install it in the server's `plugins` folder before FakeSlots).

## Build
```bash
mvn clean package
```

Install the JAR from `target/` into the server `plugins` directory and edit `plugins/FakeSlots/config.yml`.

Permission: `fakeslots.admin` (default: operators).

## Configuration
Set `tab.enabled: true` and add the names you want under `tab.names`. The entries are client-side TAB-list fakes only: they do not join the server, move, chat, or count as real online players.
