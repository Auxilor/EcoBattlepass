<div align="center">

# EcoBattlepass

**Battle passes with quests, tiers, and free and premium rewards.**

[![Version](https://img.shields.io/github/v/tag/Auxilor/EcoBattlepass?sort=semver&style=for-the-badge&label=version&color=2ea44f)](https://ecohub.wiki/resources/ecobattlepass)
[![Build](https://img.shields.io/github/actions/workflow/status/Auxilor/EcoBattlepass/build.yml?branch=master&style=for-the-badge&label=build)](https://github.com/Auxilor/EcoBattlepass/actions/workflows/build.yml)
[![Servers](https://img.shields.io/bstats/servers/31057?style=for-the-badge&color=informational)](https://bstats.org/plugin/bukkit/EcoBattlepass/31057)
[![Players](https://img.shields.io/bstats/players/31057?style=for-the-badge&color=informational)](https://bstats.org/plugin/bukkit/EcoBattlepass/31057)
[![Discord](https://img.shields.io/discord/452518336627081236?style=for-the-badge&label=discord&color=5865F2)](https://discord.gg/ZcwpSsE)

![Minecraft 1.21+](https://img.shields.io/badge/Minecraft-1.21+-62B47A?style=flat-square)
![Spigot, Paper and Folia](https://img.shields.io/badge/Spigot%20%7C%20Paper%20%7C%20Folia-supported-F7CF0D?style=flat-square)
[![License](https://img.shields.io/badge/license-GPLv3-lightgrey?style=flat-square)](LICENSE)

[Buy](#buy) · [Documentation](https://ecohub.wiki/wiki/ecobattlepass) · [Features](#features) · [Build](#build) · [Discord](https://ecohub.wiki/discord) · [Donate](https://ecohub.wiki/donate)

</div>

---

## Features

- **Several passes at once.** Run a seasonal pass beside an event pass, each with its own quests and rewards.
- **Quests that reset.** Daily, weekly and monthly quests, or any other schedule.
- **Free and premium tracks.** Separate rewards on every tier, with a premium permission for each pass.
- **Rewards from effects.** A reward can run any eco effect: give items, run commands, apply multipliers and more.
- **Custom GUIs.** Every menu is configurable, with items from ItemsAdder, Oraxen and Nexo.

## Buy

| | |
| --- | --- |
| **EcoBattlepass** | [EcoHub](https://ecohub.wiki/resources/ecobattlepass), [SpigotMC](https://www.spigotmc.org/resources/133488/), [BuiltByBit](https://builtbybit.com/resources/64474/), [VoxelShop](https://polymart.org/resource/7541) or [McModels](https://mcmodels.net/products/16914/ecobattlepass/) |
| **Requires** | [eco](https://ecohub.wiki/resources/eco) 2027.01 or newer |
| **Minecraft** | 1.21 or newer |
| **Server** | Paper (recommended), Spigot or Folia |

Put EcoBattlepass and eco in `plugins/` and restart.

> [!IMPORTANT]
> **Coming from a version before 2027.01?** Back up your server and database, then update eco and all of your eco plugins
> together. Old and new versions do not work with each other. The [eco README](https://github.com/Auxilor/eco#download) has the
> details.

## Documentation

The [wiki](https://ecohub.wiki/wiki/ecobattlepass) covers everything. Good places to start:

- [How to Make a Battlepass](ecohub/ecobattlepass/how-to-make-a-battlepass.md)
- [How to Make a Reward](ecohub/ecobattlepass/how-to-make-a-reward.md)
- [PlaceholderAPI](ecohub/ecobattlepass/placeholderapi.md)
- [Internal Placeholders](ecohub/ecobattlepass/internalplaceholders.md)
- [Commands and Permissions](ecohub/ecobattlepass/commands-and-permissions.md)
- [Plugin Config](ecohub/ecobattlepass/plugin-config.md)

## Build

You need Java 25 or newer to run Gradle.

```bash
git clone https://github.com/Auxilor/EcoBattlepass
cd EcoBattlepass
./gradlew build
```

### API

`build.gradle.kts`

```kotlin
repositories {
    maven("https://ecohub.wiki/maven/api/")
}

dependencies {
    compileOnly("wiki.ecohub:EcoBattlepass:2027.01")
}
```

Questions are welcome in the [Discord](https://ecohub.wiki/discord).

## License

EcoBattlepass is licensed under the [GNU GPLv3](LICENSE).

---

<div align="center">

### Our hosting partner

<a href="https://bearded.wtf/eco"><img src="https://ecohub.wiki/api/public/media/beardedhost-wide" alt="BeardedHost"></a>

</div>
