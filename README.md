# HHIT Mod

HHIT stands for Hide Held Item Tooltip.

## What it does

This mod hides the item name that pops up above the hotbar when you hold or switch items.
It is client-side only.

**Download:** [Modrinth](https://modrinth.com/mod/hhit/versions), [CurseForge](https://www.curseforge.com/minecraft/mc-mods/hhit-hide-held-item-name/files) or [GitHub releases](https://github.com/RickdoMasco/hide-held-item-tooltip/releases). Put the jar in your `mods` folder. [Which file do I need?](#supported-versions)

## Screenshots

Holding a diamond sword: no name above the hotbar.

![Holding a diamond sword with no item name shown](docs/screenshots/hidden.jpg)

The same sword after `/hhit off`, as in the normal game.

![Holding a diamond sword with its name above the hotbar](docs/screenshots/visible.jpg)

A renamed item can still show its name ("Always show renamed items").

![Holding a sword renamed Excalibur, with its name shown](docs/screenshots/renamed.jpg)

The settings screen (`/hhit settings` or Mod Menu).

![HHIT settings screen with a torch in the blacklist](docs/screenshots/settings.jpg)

`/hhit blacklist list` in chat.

![Chat showing the blacklist with a torch](docs/screenshots/blacklist.jpg)

## Commands

Use the following local commands in chat:

- `/hhit` toggles the setting
- `/hhit on` forces the tooltip hidden
- `/hhit off` forces the tooltip visible
- `/hhit settings` opens the settings screen (also available from [Mod Menu](https://modrinth.com/mod/modmenu) on Fabric, and from the mod list on Forge and NeoForge)
- `/hhit category <name> [on | off]` hides or shows the names of one category: `tools`, `weapons`, `armor`, `blocks`, `food`, `other` (`/hhit category` lists them)
- `/hhit renamed [on | off]` always shows the names of renamed items (items with a custom name, for example from an anvil), even when hiding is on. Off by default
- `/hhit blacklist add` keeps the name of the item in your main hand visible
- `/hhit blacklist add <item>` does the same for an item ID, such as `minecraft:diamond_sword` or `diamond_sword`, without holding it
- `/hhit blacklist remove` removes that exception
- `/hhit blacklist remove <item>` removes the exception for every item of that type (exceptions for renamed items stay)
- `/hhit blacklist list` shows all exceptions

An exception for an item without a custom name applies to every item of that type.
For a renamed item it applies only to items with exactly that name.
You can also press `H` (configurable in Controls) to toggle the setting.

Type `/hhit` in lowercase; the options after it are case-insensitive.
All other commands are sent to the server as usual.
Your preferences and exceptions are saved in `config/hhitmod.properties`.

## Client safety

The mod only changes your local HUD and chat handling.
It does not send gameplay packets or modify server state.

I cannot guarantee the policy of any specific server or anti-cheat system.

## Supported versions

| Minecraft | Fabric | Forge | NeoForge |
| --- | --- | --- | --- |
| `26.4`, `26.4.1` | yes | | 26.4.1 only |
| `26.3` | yes | | yes |
| `26.2` | yes | | yes |
| `26.1`, `26.1.1`, `26.1.2` | yes | | 26.1.2 only |
| `1.21.11` | yes | | |
| `1.21.1` | yes | | yes |
| `1.20.1` | yes | yes | |
| `1.19.2` | yes | yes | |
| `1.18.2` | yes | yes | |
| `1.16.5` | | yes | |
| `1.12.2` | | yes | |
| `1.8.9` | | yes | |
| `1.7.10` | | yes, and a separate file for GT New Horizons | |

Every "yes" is its own jar, so pick the one for your Minecraft version and loader. Lines with several Minecraft versions share one jar. NeoForge itself is still in beta for 26.4.1. Versions that are not listed, such as 1.21.4, are not supported.

File names look like `hhitmod-<HHIT version>+<Minecraft version>`, followed by `-forge` or `-neoforge`. Fabric files have nothing after the Minecraft version. On CurseForge the names have a `-` instead of the `+`. For 26.4 take the `26.4.1` file, for 26.1 and 26.1.1 the `26.1.2` file (Fabric only). The files for 1.7.10 to 1.16.5 are in the releases named "for old Forge versions".

The Fabric jars need [Fabric API](https://modrinth.com/mod/fabric-api). The Forge and NeoForge jars need no other mod, except the one for GT New Horizons: it needs [UniMixins](https://modrinth.com/mod/unimixins), which the pack already has.

Versions from `1.18.2` on are built from this branch, all from the same source tree. The older ones are in the [`legacy-forge`](https://github.com/RickdoMasco/hide-held-item-tooltip/tree/legacy-forge) branch. [CONTRIBUTING.md](CONTRIBUTING.md#how-the-repository-is-organised) explains why.

## Build

You need JDK 25, and for the Forge and NeoForge versions also JDK 17 and 21 ([details](CONTRIBUTING.md#setup)). On Windows, build the mod from the project root with:

```powershell
.\gradlew.bat build
```

This builds one jar per Minecraft version and loader in `versions/<version>/build/libs`.

To start the game for a single version, run for example:

```powershell
.\gradlew.bat :26.2:runClient
.\gradlew.bat :1.20.1-forge:runClient
```

Version-specific code is marked with Stonecutter comments such as `//? if >=26.2 {`.

## Availability

- [Modrinth](https://modrinth.com/mod/hhit)
- [CurseForge](https://www.curseforge.com/minecraft/mc-mods/hhit-hide-held-item-name)
- [GitHub releases](https://github.com/RickdoMasco/hide-held-item-tooltip/releases)

## Contributing

Bug reports, translations and pull requests are welcome. See [CONTRIBUTING.md](CONTRIBUTING.md).

## AI disclosure

Implemented with the use of AI.

## License

This project is distributed under the CC0-1.0 license.
