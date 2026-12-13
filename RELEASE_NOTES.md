A tall, silent night stalker with a burning lantern for a head. It fears torchlight, until it loses patience.

**Minecraft Java Edition 1.21.11 - Fabric**

## How to install

### PC (Windows, macOS, Linux)
1. Install **Fabric Loader** for 1.21.11: download the installer from [fabricmc.net/use](https://fabricmc.net/use/installer/), choose Minecraft **1.21.11** and press Install.
2. Download **Fabric API** for 1.21.11 from [Modrinth](https://modrinth.com/mod/fabric-api) or [CurseForge](https://www.curseforge.com/minecraft/mc-mods/fabric-api).
3. Open your mods folder. On Windows press `Win + R`, type `%appdata%\.minecraft\mods` and press Enter. Create the `mods` folder if it does not exist.
4. Put **both** files in it: the Fabric API jar and `lantern-warden-1.0.0.jar` (from the Assets list below).
5. Start the Minecraft Launcher, select the **fabric-loader-1.21.11** profile and press Play.

### Android (Zalith Launcher)
1. Add a new version in Zalith: Minecraft **1.21.11**, with the **Fabric** loader enabled.
2. Put the Fabric API jar and `lantern-warden-1.0.0.jar` in that version's `mods` folder (the game folder is shown in the launcher settings).
3. Launch the Fabric version.

You need Java 21. The official launcher and Zalith bring their own, you do not have to install anything.

### Optional: skin pack (works with offline accounts)
Download `LanternWarden_SkinPack.zip` from Assets and put it in the `resourcepacks` folder, then enable it in Options > Resource Packs. It replaces the default skins with the Lantern Warden skin. Do not unzip it.

## Playing
- **Spawn egg:** Creative inventory, Spawn Eggs tab.
- **Summon:** `/summon lanternwarden:lantern_warden`
- **Cloak:** *Lantern Warden's Cloak*, Combat tab, or `/give @s lanternwarden:warden_cloak`. Worn in the chestplate slot, cosmetic only. The warden drops it 30% of the time.
- **Natural spawns:** at night in forests, taigas, swamps and pale gardens, only on **Normal** difficulty or higher.

## Commands (need operator permission)
- `/lanternwarden height <feet>`: resizes nearby wardens (40 to 120 ft).
- `/lanternwarden gamemode <true|false>`: turns the Creative-to-Survival behavior on or off.

## What it does
- 40 ft tall at minimum, it can loom up to 80 ft on its own.
- Hesitates around torches and lanterns, then loses patience and lunges.
- Freezes while you stare at it from afar.
- Night falls when it spawns (Overworld).
- A Creative player that it sees for 5 seconds is forced into Survival or Adventure (toggle with the command above).
- Hits apply Darkness and Slowness. Tolling bell and heartbeat ambience.
- Spawn egg, loot, 20 languages.

First release. Please report bugs in the Issues tab.
