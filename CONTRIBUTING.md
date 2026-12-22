# Contributing to HHIT

Thanks for helping. HHIT is a small client-side Fabric mod, so the rules are short.

## Before you start

- **Bugs:** open an issue with the Minecraft version, the HHIT version, other mods installed and, if there is one, the game log.
- **New features:** open an issue first, or comment on an existing one, so we can agree on the idea before you write code.
- **Small fixes** (typos, translations, obvious bugs) can go straight to a pull request.

By contributing you agree that your work is released under [CC0-1.0](LICENSE), like the rest of the project.

## Ground rules

- **Client-side only.** HHIT must never send anything to the server or change how the game plays. It only hides a piece of the HUD.
- **One topic per pull request**, split into small commits that each build.
- **Code and comments in English.**

## Setup

You need **JDK 25**. It builds every version. To start the game for an older version you also need the JDK that version runs on: **JDK 17** for 1.18.2, 1.19.2 and 1.20.1, **JDK 21** for 1.21.1 and 1.21.11. Gradle finds installed JDKs by itself.

```sh
git clone https://github.com/RickdoMasco/hide-held-item-tooltip.git
cd hide-held-item-tooltip
./gradlew build
```

On Windows use `.\gradlew.bat` instead of `./gradlew`. `build` compiles every supported Minecraft version, runs the tests and puts one jar per version in `versions/<minecraft>/build/libs`.

Start the game for one version with:

```sh
./gradlew :26.2:runClient
```

The development client also loads [Mod Menu](https://modrinth.com/mod/modmenu), so you can test the settings button there.

## One source tree, several Minecraft versions

The project uses [Stonecutter](https://stonecutter.kikugie.dev/). Each supported version has a `versions/<minecraft>/gradle.properties` with its Minecraft, Java, Fabric Loader, Fabric API and Mod Menu versions. `loader_min` is the oldest Fabric Loader the jar accepts; without it the jar asks for `loader_version`.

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

Two things are different for the older versions:

- Minecraft before 26.1 is obfuscated, so those versions use another Loom plugin with Mojang's mappings. `build.gradle` picks the plugin by itself.
- Before 1.20 the settings screen is `HHITOldSettingsScreen`, because the game had none of the layout classes that `HHITSettingsScreen` uses. Change both when you change one.

## Tests

- `./gradlew build` runs the unit tests on every version. They cover the config file, the blacklist, the categories, the command tree and the language files.
- Add or update a test when you change one of those parts.
- Test in game too, at least on the oldest and the newest supported version, and say in the pull request what you tried.

## Translations

Texts live in `src/client/resources/assets/hhitmod/lang/`. `en_us.json` is the source.

- To fix a translation, edit that language's file and open a pull request.
- To add a language, copy `en_us.json` to the game's language code (for example `nl_nl.json`) and translate the values.
- Keep every key and every `%s` placeholder. A test fails the build if a file has missing or extra keys, or a different number of placeholders.
- Only Italian has been checked by a native speaker. The other languages were machine-translated, so corrections are very welcome.

## Branches and commits

- Branch names describe the change: `feat/blacklist-search`, `fix/settings-crash`, `docs/readme-typo`, `ci/cache`.
- Commit messages start with a type: `feat:`, `fix:`, `docs:`, `ci:`, `chore:`, `test:` or `refactor:`, then say what changed in a short sentence.
- Pull requests target the default branch.

## Use of AI

You may use AI tools, under three conditions:

1. **Say so in the pull request:** which parts were written or changed with AI.
2. **You are responsible for the code.** You must understand every line, have tested it and be able to explain it in the review.
3. **No AI-generated images or other art**, in the mod or on its pages ([Modrinth rules](https://modrinth.com/legal/rules)).

Pull requests that look generated and untested may be closed without a full review.

## Releasing (maintainers)

1. Set `mod_version` in `gradle.properties` (for example `1.2.0`, or `1.2.0-beta.1` for a beta) and merge it.
2. Write the release notes in `changelog/<version>.md` (Markdown), for example `changelog/1.2.0.md`. They are used on GitHub and on Modrinth. Without that file GitHub generates the notes from the merged pull requests.
3. Push a tag with the same version: `git tag v1.2.0 && git push origin v1.2.0`.
4. The `publish` workflow builds every version, creates the GitHub release and uploads each jar to Modrinth. It needs the `MODRINTH_TOKEN` repository secret (a Modrinth personal access token with the "Create versions" scope).

To support a new Minecraft version, add it to `settings.gradle` and create `versions/<minecraft>/gradle.properties`. A patch release with the same API (such as `26.1.1`) is added to `game_versions` of the existing version instead, after building and testing against it.

## Pull request checklist

- [ ] `./gradlew build` passes.
- [ ] Tested in game (versions and steps listed in the description).
- [ ] `README.md` updated if commands or behaviour changed.
- [ ] New texts added to `en_us.json` (and to `it_it.json` if you can).
- [ ] AI use declared, if any.
