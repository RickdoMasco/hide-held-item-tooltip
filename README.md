# HHIT Mod

HHIT stands for Hide Held Item Tooltip.

## What it does

This mod hides the item-name tooltip that appears when you hold an item.
It is client-side only.

## Screenshots

Holding a diamond sword: no name above the hotbar.

![Holding a diamond sword with no item name shown](docs/screenshots/hidden.jpg)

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
- `/hhit settings` opens the settings screen (also available from [Mod Menu](https://modrinth.com/mod/modmenu) if installed)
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

HHIT is a Fabric mod and needs [Fabric API](https://modrinth.com/mod/fabric-api). Each line below is one jar:

- Minecraft `1.18.2`
- Minecraft `1.19.2`
- Minecraft `1.20.1`
- Minecraft `1.21.1`
- Minecraft `1.21.11`
- Minecraft `26.1`, `26.1.1` and `26.1.2` (one jar)
- Minecraft `26.2`
- Minecraft `26.3`
- Minecraft `26.4` and `26.4.1` (one jar)

All versions are built from the same source tree with [Stonecutter](https://stonecutter.kikugie.dev/).

## Build

On Windows, build the mod from the project root with:

```powershell
.\gradlew.bat build
```

This builds one jar per Minecraft version in `versions/<minecraft>/build/libs`.

To start the game for a single version, run for example:

```powershell
.\gradlew.bat :26.2:runClient
```

Version-specific code is marked with Stonecutter comments such as `//? if >=26.2 {`.

## Availability

- [Modrinth](https://modrinth.com/mod/hhit)

## Contributing

Bug reports, translations and pull requests are welcome. See [CONTRIBUTING.md](CONTRIBUTING.md).

## AI disclosure

Implemented with the use of AI.

## License

This project is distributed under the CC0-1.0 license.
