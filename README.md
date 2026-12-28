# HHIT Mod for old Forge versions

HHIT stands for Hide Held Item Tooltip. It is a client-side mod that hides the item name that pops up above the hotbar.

This branch holds the versions for Minecraft before 1.18.2. Newer versions, the full description and the list of commands are on the [`main` branch](https://github.com/RickdoMasco/hide-held-item-tooltip).

**Download:** [Modrinth](https://modrinth.com/mod/hhit/versions?l=forge), [CurseForge](https://www.curseforge.com/minecraft/mc-mods/hhit-hide-held-item-name/files) or the [GitHub releases](https://github.com/RickdoMasco/hide-held-item-tooltip/releases) named "for old Forge versions". Put the jar in your `mods` folder.

## Which file do I need?

| Minecraft | File name ends with | Other mods needed |
| --- | --- | --- |
| 1.16.5 (Forge 36.2 or newer) | `1.16.5-forge` | none |
| 1.12.2 | `1.12.2-forge` | none |
| 1.8.9 | `1.8.9-forge` | none |
| 1.7.10 | `1.7.10-forge` | none |
| 1.7.10, [GT New Horizons](https://www.gtnewhorizons.com/) modpack | `1.7.10-gtnh` | [UniMixins](https://modrinth.com/mod/unimixins), already in the pack |

There are two files for 1.7.10. **Install only one of them:**

- `1.7.10-forge` is for normal Forge and every other modpack.
- `1.7.10-gtnh` is made for GT New Horizons. It skips drawing the name with a mixin and leaves the game's own fields alone, so it does not get in the way of the many mods in the pack that also touch the HUD. It also hides the name of the held item in the pack's info HUD (InGame Info XML) at the left of the screen.

Both sort the tools and weapons of big mods such as GregTech and Tinkers' Construct into the right category.

## What is different from the newer versions

The commands, the hotkey, the categories, the blacklist and the settings screen work as on newer versions. The settings open with `/hhit settings` or with the Config button in the mod list.

On 1.16.5 type `/hhit` in lower case: this Forge version has no client commands, so the mod reads it from the chat.

Before Minecraft 1.13 many items share one ID and differ by a number. The blacklist uses that number: `/hhit blacklist add dye:4` keeps only lapis lazuli visible, `/hhit blacklist add dye` every dye.

## How this branch is organised

```
common/          code that does not touch the game, translations and icon, shared by every version
forge-1.7.10/    one independent Gradle project per version
gtnh-1.7.10/     uses the sources of forge-1.7.10 and adds only what is different
forge-1.8.9/
forge-1.12.2/
forge-1.16.5/
build-all.sh     builds everything and collects the jars in build/jars
```

`common` has the settings, the blacklist, the categories and the whole `/hhit` command. It reaches the game only through the `HHITGame` interface, so it can be unit tested without Minecraft. Each version compiles those sources into its own jar and adds what depends on the game: `HHITGame`, hiding the name, the settings screen, the hotkey and sorting items into categories.

Why these versions are not in the source tree of `main` is explained in its [CONTRIBUTING](https://github.com/RickdoMasco/hide-held-item-tooltip/blob/main/CONTRIBUTING.md#how-the-repository-is-organised). The rules there (client-side only, tests, commits, use of AI) apply here too.

## Build

You need **JDK 8**, which compiles the mod, and **JDK 25**, which runs Gradle. For 1.8.9 Gradle needs JDK 21 and downloads it by itself if it is missing. Every folder is built on its own:

```sh
cd forge-1.12.2
./gradlew build        # the jar is in build/libs
./gradlew runClient    # starts the game with the mod
```

On Windows use `.\gradlew.bat`. The tests of the shared code run with `./gradlew -p common build` from the root folder.

- **Code in `common` must stay on Java 8** and must not use game classes, not even `net.minecraft.util`.
- **Translations** are the JSON files in `common/lang`, with the same keys as on `main`. The `.lang` files that Minecraft reads before 1.13 are generated from them.
- **Test the finished jar in a normal Forge installation**, not only with `runClient`. Outside the development client the game's fields and methods have other names.

## Releasing (maintainers)

1. Set `mod_version` in `gradle.properties`. It is one number for all the old versions. Use the next number that neither this branch nor `main` has used, because Modrinth lists the files of both together.
2. Write the release notes in `changelog/<version>.md`.
3. Push a tag: `git tag legacy-v1.4.3 && git push origin legacy-v1.4.3`. The `publish` workflow builds everything, creates the GitHub release and uploads the jars to Modrinth.

## AI disclosure

Implemented with the use of AI.

## License

CC0-1.0, see [LICENSE](LICENSE).
