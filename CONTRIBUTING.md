# Contributing to HHIT

Thanks for helping. HHIT is a small client-side mod for Fabric, Forge and NeoForge, so the rules are short.

## Before you start

- **Bugs:** open an issue with the Minecraft version, the mod loader, the HHIT version, other mods installed and, if there is one, the game log.
- **New features:** open an issue first, or comment on an existing one, so we can agree on the idea before you write code.
- **Small fixes** (typos, translations, obvious bugs) can go straight to a pull request.

By contributing you agree that your work is released under [CC0-1.0](LICENSE), like the rest of the project.

## Ground rules

- **Client-side only.** HHIT must never send anything to the server or change how the game plays. It only hides a piece of the HUD.
- **One topic per pull request**, split into small commits that each build.
- **Code and comments in English.**

## How the repository is organised

HHIT supports Minecraft versions that are more than ten years apart. They are split over two branches:

| Branch | Minecraft | How it works |
| --- | --- | --- |
| `main` | 1.18.2 and newer (Fabric, Forge, NeoForge) | One source tree. [Stonecutter](https://stonecutter.kikugie.dev/) builds every version from it. |
| `legacy-forge` | 1.7.10, 1.8.9, 1.12.2 and 1.16.5 (Forge) | One small, independent Gradle project per version, plus a `common` folder they all compile in. |

**Why one source tree on `main`?** From 1.18.2 on, the code is almost the same everywhere: the same Java features, Mojang's names for the game's classes, and a few calls that changed. A fix written once reaches every version, and one `./gradlew build` shows whether it works on all of them. With a branch per version, every fix would have to be copied to each branch.

**Why not the old versions too?** They run on Java 8, most of them use other names for the game's classes, and they need different Gradle plugins that do not run in one build. In the shared tree nearly every line would need a version comment. Each one is therefore a project of its own, and only the code that does not touch the game (settings, blacklist, categories, the `/hhit` command, translations) is shared, in `common`.

**Why a separate branch for them?** The old versions no longer change, so their code rarely does either. A separate branch keeps the slow old toolchains out of the normal build and lets them be released on their own.

The two branches are never merged into each other. A change that should reach the old versions too needs a second pull request, against `legacy-forge`. That branch has its own README with the setup. Some small classes, their tests and the translations exist on both branches. The `compare-legacy` check warns when a copy was changed on only one of them. It runs only on `main`, so a change made on `legacy-forge` shows up with the next pull request here. `.github/compare_legacy.py` lists the compared files.

The rest of this page is about `main`, unless it says otherwise.

## Setup

You need **JDK 25**, which runs Gradle and builds the Fabric versions. To start the game for an older version you also need the JDK that version runs on: **JDK 17** for 1.18.2, 1.19.2 and 1.20.1, **JDK 21** for 1.21.1 and 1.21.11. The Forge and NeoForge versions need that JDK for building as well. Gradle finds installed JDKs by itself.

```sh
git clone https://github.com/RickdoMasco/hide-held-item-tooltip.git
cd hide-held-item-tooltip
./gradlew build
```

On Windows use `.\gradlew.bat` instead of `./gradlew`. `build` compiles every supported Minecraft version, runs the tests and puts one jar per version in `versions/<version>/build/libs`. The first build takes a while, because the Forge and NeoForge versions decompile the game.

Start the game for one version with:

```sh
./gradlew :26.2:runClient
./gradlew :1.20.1-forge:runClient
```

On Fabric the development client also loads [Mod Menu](https://modrinth.com/mod/modmenu), so you can test the settings button there.

## One source tree, several Minecraft versions

Each supported version has a folder in `versions/`. Fabric versions are named after the Minecraft version (`1.20.1`), the others end with the loader (`1.20.1-forge`, `1.21.1-neoforge`). Its `gradle.properties` lists the versions of Minecraft, Java, the loader and, on Fabric, Fabric API and Mod Menu. `loader_min` is the oldest loader the jar accepts; on Fabric it can be left out, and then the jar asks for `loader_version`.

The files in `src/` are written for the **active version**, `26.1.2`. Where an API differs between versions, the code is wrapped in version comments:

```java
//? if >=26.2 {
/*Minecraft.getInstance().gui.setScreen(screen);
*///?} else {
Minecraft.getInstance().setScreen(screen);
//?}
```

To edit code for another version, switch the active version with the Gradle tasks in the `stonecutter` group (`Set active project to 26.3`, for example; IntelliJ lists them in the Gradle panel). **Run `Reset active project` before committing**, so `src/` is back on `26.1.2`.

Keep version blocks as small as possible: only the lines that really differ. Calls that differ between versions and are used in several places go in `HHITCompat` and `HHITText`.

### Packages

The code is in `src/client/java/com/rickdomasco/hidehelditemtooltip/client`:

| Package | What is in it |
| --- | --- |
| `client` | `HHITModClient` that starts the mod and answers whether a name is hidden, `HideRule` with the rule for that answer, `HHITItemCategories` that finds the category of an item, and `HHITHotkey` with the key that turns hiding on and off |
| `client.config` | `HHITSettings` with all the player's settings, and what it is made of: the settings file (`HHITConfig`), the blacklist, the list of categories (`HideCategory`) and which of them are hidden (`HHITCategories`). No game classes here |
| `client.command` | the `/hhit` command |
| `client.screen` | the settings screens, and `HHITScreens` that opens the right one |
| `client.compat` | calls that differ between Minecraft versions and are used in several places |
| `client.platform` | the classes that only one or two loaders use, for example to start the mod |
| `client.mixin` | the mixin that hides the name. A mixin is a class that adds code to one of the game's own classes |

New to the code? Follow what happens when the game wants to draw an item name:

1. The game calls its own method that draws the name. `SelectedItemNameMixin` runs first and asks `HHITModClient.shouldHideHeldItemTooltip`.
2. `HHITModClient` collects the facts: is hiding on, what category is the item, is it in the blacklist, was it renamed?
3. `HideRule.shouldHide` turns those facts into yes or no. On yes, the mixin stops the game's method and no name appears.

The settings are in `HHITSettings`, which reads `config/hhitmod.properties` when the game starts. The command, the hotkey and the settings screen all change them there, and every change is written to the file at once.

### Mod loaders

The mod itself does not know which loader it runs on. Only these classes do, and each jar contains only those of its own loader:

| Class | Loader | What it does |
| --- | --- | --- |
| `HHITFabricClient`, `HHITModMenu` | Fabric | starts the mod, adds the Mod Menu button |
| `HHITForge`, `HHITForgeClient` | Forge | starts the mod, adds the Config button in the mod list |
| `HHITNeoForge` | NeoForge | the same for NeoForge |
| `HHITChatFeedback` | Forge, NeoForge | shows the command's answers in chat |

They register the hotkey, the `/hhit` command and the tick, then hand over to `HHITModClient`. Everything else is shared, so do not import loader classes there. If a shared class must differ, use a loader condition: `//? if forge {`, `//? if neoforge {`.

The build is split the same way: `build.gradle` for Fabric (Loom), `build.forge.gradle` for Forge and NeoForge (ModDevGradle), and `gradle/shared.gradle` for what is the same everywhere.

`SelectedItemNameMixin` is the one place that hides the name. **On Forge, test it with the finished jar in a normal Forge installation**, not only with `runClient`: outside the development client the game's methods have other names, and a wrong target shows up only there.

### Older versions

Some things are different for the older versions:

- Minecraft before 26.1 is obfuscated, so those versions use another Loom plugin with Mojang's mappings. `build.gradle` picks the plugin by itself.
- Before 1.20 the settings screen is `HHITOldSettingsScreen`, because the game had none of the layout classes that `HHITSettingsScreen` uses. Change both when you change one.

## Tests

- `./gradlew build` runs the unit tests on every version. They cover the config file, the blacklist, the categories, the command tree and the language files.
- The game tests in `src/gametest` start the real game, type commands, press keys and look at screenshots to see whether the item name is there. Start them with `./gradlew :26.4.1:runClientGameTest`; the game opens, plays by itself for about a minute and closes. The screenshots are in `versions/26.4.1/build/run/clientGameTest/screenshots`. They exist for Fabric 1.21.11 and newer, because Fabric API has no such tests for older versions. GitHub runs them on every pull request.
- Add or update a test when you change one of those parts.
- Test in game by hand too, at least on the oldest and the newest supported version, and say in the pull request what you tried.

## Translations

Texts live in `src/client/resources/assets/hhitmod/lang/`. `en_us.json` is the source.

- To fix a translation, edit that language's file and open a pull request.
- To add a language, copy `en_us.json` to the game's language code (for example `nl_nl.json`) and translate the values.
- Keep every key and every `%s` placeholder. A test fails the build if a file has missing or extra keys, or a different number of placeholders.
- Only Italian has been checked by a native speaker. The other languages were machine-translated, so corrections are very welcome.

## Branches and commits

- Branch names describe the change: `feat/blacklist-search`, `fix/settings-crash`, `docs/readme-typo`, `ci/cache`.
- Commit messages start with a type: `feat:`, `fix:`, `docs:`, `ci:`, `chore:`, `test:` or `refactor:`, then say what changed in a short sentence.
- Pull requests target `main`. Only changes to the old versions (1.7.10 to 1.16.5) target `legacy-forge`.

## Use of AI

You may use AI tools, under three conditions:

1. **Say so in the pull request:** which parts were written or changed with AI.
2. **You are responsible for the code.** You must understand every line, have tested it and be able to explain it in the review.
3. **No AI-generated images or other art**, in the mod or on its pages ([Modrinth rules](https://modrinth.com/legal/rules)).

Pull requests that look generated and untested may be closed without a full review.

## Releasing (maintainers)

1. Set `mod_version` in `gradle.properties` (for example `1.2.0`, or `1.2.0-beta.1` for a beta) and merge it.
2. Write the release notes in `changelog/<version>.md` (Markdown), for example `changelog/1.2.0.md`. They are used on GitHub and on Modrinth. Without that file GitHub generates the notes from the merged pull requests.
3. Push a tag with the same version: `git tag v1.2.0 && git push origin v1.2.0`. Merging alone publishes nothing.
4. The `publish` workflow builds every version, creates the GitHub release and uploads each jar to Modrinth. It needs the `MODRINTH_TOKEN` repository secret (a Modrinth personal access token with the "Create versions" scope).
5. When the release is on GitHub, run the `curseforge` workflow by hand: Actions > curseforge > Run workflow, with the tag. It uploads the jars of that GitHub release to CurseForge, also for `legacy-v*` tags. It starts as a dry run that only prints the data; untick "dry run" to upload. It needs the `CURSEFORGE_TOKEN` repository secret. Run it once per release: a second run uploads the same files again. If it stops halfway, run it again and list only the missing jars under "files".

The old Forge versions are released from the `legacy-forge` branch with tags like `legacy-v1.4.3`. See the README of that branch. Both branches share one sequence of version numbers, because Modrinth lists their files together: before a release, take the next number that neither branch has used.

To support a new Minecraft version, add it to `settings.gradle` and create `versions/<version>/gradle.properties`. For a Fabric version, also add it to the list in `.github/workflows/game-tests.yml`. For a new Forge or NeoForge version, add it to the list that uses `build.forge.gradle`, and check which `renderSelectedItemName` method (`extractSelectedItemName` since 26.1) the loader calls. If the mixin picks the wrong one, the build still passes and the names simply stay visible, so test it in game. A patch release with the same API (such as `26.1.1`) is added to `game_versions` of the existing version instead, after building and testing against it.

## Pull request checklist

- [ ] `./gradlew build` passes.
- [ ] Tested in game (versions and steps listed in the description).
- [ ] `README.md` updated if commands or behaviour changed.
- [ ] New texts added to `en_us.json` (and to `it_it.json` if you can).
- [ ] AI use declared, if any.
