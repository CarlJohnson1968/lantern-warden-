# Lantern Warden (Fabric, Minecraft 1.21.11)

An original night-stalker mob with a burning lantern for a head.

- Spawns at night in forests, taigas, swamps and pale gardens (max 1 per chunk).
- Hesitates around players holding a torch or lantern, then loses patience and lunges.
- Hits apply Darkness and Slowness. Fades away at dawn when it has no target.
- Drops chains and, sometimes, a soul lantern.

## Build
    ./gradlew build
The jar is written to build/libs/. Needs JDK 21 and Gradle 9+ (run `gradle wrapper` once if no wrapper is present).

## Test in game
    ./gradlew runClient
    /summon lanternwarden:lantern_warden
