# Zombie Plague Mod 2 — 1.20.1 Forge port

Unofficial port of **Zombie Plague Mod 2** (original for Minecraft 1.7.10, Forge 10.13.4, written by
**alfabouh**) to **Minecraft 1.20.1 / Forge 47.4.32**.

> Original author: **alfabouh**. Mod id is kept as `zombieplague2`. The original 1.7.10 mod is the source of
> truth for all content: blocks, items, recipes, numbers, GUIs, models and world generation.

## Requirements

- Minecraft **1.20.1**
- **Forge 47.4.32+** (loader range `[47,)`)
- **Java 17+** (the 1.20.1 runtime)

No other mods are required. Works in singleplayer and on a dedicated server.

## What's inside

- **62+ blocks** — concrete, roads, lamps, reinforced blocks, decorative blocks, ore blocks, and the
  loot-case / loot-safe family (18 tiers + tier X safe).
- **350+ items** — firearms with attachments and ammo, melee weapons, armor, medicine, food, tools,
  books, fun content.
- **38 entities** — rockets, flares, acid and holy water projectiles, grenades, plus 13 zombie mobs
  with their own skins.
- **4 fluids**, radiation, oxygen and infection mechanics.
- **World generation**: bunkers, cities, labs, military sites and others (185 `.struct` structures in
  the original 1.7.10 mod; structural worldgen is being ported).
- Full **English and Russian** localization.
- Game rules and a common config file (`config/zombieplague2-common.toml`).

The port is built in batches and verified against the 1.7.10 reference; a content map lives in the
port notes.

## Installation

1. Install Minecraft 1.20.1 and Forge 47.4.32.
2. Drop `zombieplague2-1.6.35_1.jar` into your `mods` folder.
3. Launch the game.

## Building from source

Requires JDK 17+ and Gradle (wrapper included).

```bash
# compile only
./gradlew compileJava --offline

# release jar (jar + reobf renameJar + processResources)
./gradlew releaseJar --offline
```

The release jar appears at `build/libs/zombieplague2-1.6.35_1.jar` (the `-unobfuscated` jar is for
IDE/debug use only).

## Credits & license

- **Original mod**: Zombie Plague Mod 2 by **alfabouh** (Minecraft 1.7.10, Forge 10.13.4, version
  `1.6.35_1`). All content, code, art, sounds and names belong to the original author.
- **Port**: 1.20.1 / Forge 47.4.32 port, mod id `zombieplague2`, version `1.6.35_1`.
- The original mod ships no LICENSE file; the port metadata marks the license as *All Rights
  Reserved* and keeps the original author as the mod author. **Redistribution is at the original
  author's discretion** — contact alfabouh before republishing.
- Forge/MDK code in this repository is licensed as described in `LICENSE.txt` (LGPL 2.1) and
  `CREDITS.txt`.

## Reporting bugs

Open an issue on the GitHub repository. Please include:

- Minecraft 1.20.1, Forge 47.4.32, Java 17 — and the jar name you ran;
- a crash report or `logs/latest.log` (https://mclo.gs);
- what you did, and whether other mods were installed.

The 1.7.10 mod is the reference: if something works differently from 1.7.10, say so and attach a
screenshot of both.
