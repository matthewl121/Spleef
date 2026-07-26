# Spleef

Minecraft plugin scaffold for the **MC.Radical.Cool** server.

## What is set up

- Maven build for a Paper plugin
- Java 21 source target
- Plugin entry point and `plugin.yml`
- A mansion-style lobby room where players join before the match starts
- `/spleef pos1`, `/spleef pos2`, `/spleef arena create`, `/spleef join`, `/spleef leave`, `/spleef size`, `/spleef levels`, and `/spleef start` commands
- A glass staging floor above the first level for up to 10 players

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
3. Run `/spleef arena create` to build the mansion-style lobby room and glass staging floor.
4. Have the host set the match size with `/spleef size <number>` and the level count with `/spleef levels <number>`.
5. Have players use `/spleef join` to spawn into the lobby room.
6. Run `/spleef start` to build the configured snow floors, remove the glass staging floor, and drop everyone into the match.
7. Use `/spleef arena info` to confirm the stored lobby and match settings.

## Next steps

- Add arena management and match flow.
- Add join/leave commands and player state handling.
- Wire in scoreboard, countdown, and win detection.
