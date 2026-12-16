# ImpactMine

ImpactMine is a Fabric mod for Minecraft Java 1.21.1. Its first feature is the **Excavation** enchantment: one successful pickaxe break attempts to mine the surrounding 3×3 plane.

## MVP features

- Rare level-I **Excavation** enchantment.
- Supported by vanilla wooden, stone, iron, golden, diamond and netherite pickaxes.
- Random enchanted-book trades from Librarian villagers.
- Optional support for all biome common pools when the experimental Villager Trade Rebalance is enabled.
- Uses the server's normal player block-breaking interaction for the eight surrounding blocks, preserving normal drops, XP, Fortune/Silk Touch behavior, durability, and Fabric break-event integrations.
- Skips air, unbreakable blocks, block entities/containers, and blocks outside the vanilla pickaxe-mineable tag.
- 3×3 plane follows the face being mined.
- Layered sound feedback and particles.

## Getting the enchantment

Find a **Librarian** and check its random enchanted-book trades. The enchantment is intentionally added to the villager trade pool, but not the enchanting-table pool.

For development testing, hold a pickaxe and run:

```mcfunction
/enchant @s impactmine:excavation
```

## Requirements

- Minecraft Java Edition **1.21.1**
- Fabric Loader **0.16.14 or newer**
- Fabric API **0.116.7+1.21.1**
- Java **21**

For single-player, install Fabric Loader, Fabric API and the mod in the client. For multiplayer, install the mod and Fabric API on the server and on every connecting client.

## Build

Open a terminal in this directory:

```shell
gradle clean build
```

The JAR is written to `build/libs/`. To launch a development client, run `gradle runClient`.

## Known limitations

- The sound is a temporary layered combination of vanilla anvil and amethyst sounds. Original OGG sound design is planned.
- The MVP currently targets vanilla pickaxes. Compatibility with modded pickaxes, claim systems and third-party tool mods needs dedicated integration tests.
- No configuration screen is included yet.
- This commit contains the source project; a successful Gradle build still needs confirmation by CI or a local build.

## Location

This project lives in `minecraft/impactmine/` to keep it separate from the other files in the parent `Serendias-Mods` repository.
