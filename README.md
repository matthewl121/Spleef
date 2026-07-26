# Spleef

Minecraft plugin scaffold for the **MC.Radical.Cool** server.

## What is set up

- Maven build for a Paper plugin
- Java 21 source target
- Plugin entry point and `plugin.yml`
- A six-floor Spleef arena setup flow
- `/spleef pos1`, `/spleef pos2`, and `/spleef arena create` commands

## Build

```bash
mvn package
```

The compiled jar will be in `target/`.

## Deploy

1. Build the jar with `mvn package`.
2. Copy the jar from `target/` into the server's `plugins/` folder.
3. Make sure the server runs a Paper version compatible with the `paper.version` in `pom.xml`.

## Arena Setup

1. Stand at one corner of the arena and run `/spleef pos1`.
2. Stand at the opposite corner and run `/spleef pos2`.
3. Run `/spleef arena create` to build the six snow floors and the lava layer below the bottom floor.
4. Use `/spleef arena info` to confirm the stored arena bounds.

## Next steps

- Add arena management and match flow.
- Add join/leave commands and player state handling.
- Wire in scoreboard, countdown, and win detection.
