# HHIT Mod

HHIT stands for Hide Held Item Tooltip.

## What it does

This mod hides the item-name tooltip that appears when you hold an item.
It is client-side only.

## Commands

Use the following local commands in chat:

- `/hhit` toggles the setting
- `/hhit on` forces the tooltip hidden
- `/hhit off` forces the tooltip visible

Type `/hhit` in lowercase; the options after it (`on`, `off`) are case-insensitive.
All other commands are sent to the server as usual.
Your preference is saved in `config/hhitmod.properties`.

## Client safety

The mod only changes your local HUD and chat handling.
It does not send gameplay packets or modify server state.

I cannot guarantee the policy of any specific server or anti-cheat system.

## Supported versions

- Minecraft `26.1.2`
- Minecraft `26.2`
- Minecraft `26.3`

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

## AI disclosure

Implemented with the use of AI.

## License

This project is distributed under the CC0-1.0 license.
