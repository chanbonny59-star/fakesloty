# FakeSlots

Paper 1.21+ plugin (Java 21) that customizes server-list player counts and MOTD.

## Features
- Fixed or randomized displayed online count.
- Custom displayed maximum slots.
- Rotating MOTD frames with legacy color codes.
- /fakeslots reload command.

## Build
```bash
mvn clean package
```

Install the JAR from target/ into the server plugins directory and edit plugins/FakeSlots/config.yml.

Permission: fakeslots.admin (default: operators).

## Scope
This changes only the server-list ping response. It does not create actual player connections or change the real online player list. The sample names are currently configuration placeholders: Bukkit's ServerListPingEvent does not provide a setter for custom hover-list profiles, so that part needs a Paper-specific implementation in a later step.
