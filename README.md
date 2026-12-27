# FakeSlots

Paper 1.21+ plugin (Java 21) that customizes the Minecraft server-list ping response.

## Features
- Fixed or randomized displayed online count.
- Custom displayed maximum slots.
- Fake sample names shown when hovering the player count (up to 12 configured names).
- Rotating MOTD frames with legacy `&` colors.
- `/fakeslots reload` command.

## Build
```bash
mvn clean package
```

Install the JAR from `target/` into the server `plugins` directory and edit `plugins/FakeSlots/config.yml`.

Permission: `fakeslots.admin` (default: operators).

## Important
FakeSlots changes only the server-list ping response. It does not create real player connections or change the actual online player list. Fake sample names are display-only entries in the server-list hover response.
