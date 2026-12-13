# Lantern Warden Mod (Fabric, Minecraft 1.21.11)

An original night-stalker mob with a burning lantern for a head.

- Spawns at night in forests, taigas, swamps and pale gardens (max 1 per chunk).
- Hesitates around players holding a torch or lantern, then loses patience and lunges.
- Hits apply Darkness and Slowness. It never despawns on its own.
- Night falls when it spawns: in the Overworld, the sky turns to night as soon as one appears.
- Strips power: a warden that sees a Creative player for 5 seconds forces them into Survival or Adventure at random. Toggle with `/lanternwarden gamemode false`.
- Drops chains and, sometimes, a soul lantern.

## Build
    ./gradlew build
The jar is written to build/libs/. Needs JDK 21 and Gradle 9+ (run `gradle wrapper` once if no wrapper is present).

## Test in game
    ./gradlew runClient
    /summon lanternwarden:lantern_warden
