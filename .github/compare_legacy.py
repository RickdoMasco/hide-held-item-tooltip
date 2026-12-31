"""Checks that the files which exist on both main and legacy-forge still say the same.

The two branches cannot share a file, so each has its own copy. A change to one of these files is easy to
forget on the other branch. Run it from the root folder, after `git fetch origin legacy-forge`:

    python .github/compare_legacy.py origin/legacy-forge
"""
import subprocess
import sys

MAIN_CODE = "src/client/java/com/rickdomasco/hidehelditemtooltip/client/"
MAIN_TESTS = "src/test/java/com/rickdomasco/hidehelditemtooltip/client/"
MAIN_LANG = "src/client/resources/assets/hhitmod/lang/"
LEGACY_CODE = "common/src/main/java/com/rickdomasco/hidehelditemtooltip/"
LEGACY_TESTS = "common/src/test/java/com/rickdomasco/hidehelditemtooltip/"
LEGACY_LANG = "common/lang/"

# Path on main -> path on legacy-forge. HHITConfig, HHITBlacklist and HHITSettings are not here, because the old
# versions need slightly different code. The same tests for HHITConfig and HHITBlacklist keep those two in step.
# HHITSettingsTest and HHITLangFilesTest also differ between the branches, so they are not here either.
PAIRS = {
    MAIN_CODE + "HideRule.java": LEGACY_CODE + "HideRule.java",
    MAIN_CODE + "config/HideCategory.java": LEGACY_CODE + "HideCategory.java",
    MAIN_CODE + "config/HHITCategories.java": LEGACY_CODE + "HHITCategories.java",
    MAIN_TESTS + "HideRuleTest.java": LEGACY_TESTS + "HideRuleTest.java",
    MAIN_TESTS + "config/HHITBlacklistTest.java": LEGACY_TESTS + "HHITBlacklistTest.java",
    MAIN_TESTS + "config/HHITCategoriesTest.java": LEGACY_TESTS + "HHITCategoriesTest.java",
    MAIN_TESTS + "config/HHITConfigTest.java": LEGACY_TESTS + "HHITConfigTest.java",
}


def git(*arguments):
    return subprocess.run(["git", *arguments], check=True, capture_output=True, encoding="utf-8").stdout


def files_in(revision, folder):
    return {path[len(folder):] for path in git("ls-tree", "--name-only", revision, folder).splitlines()}


def content(revision, path):
    """The lines of a file, or None if it does not exist. The package line always differs, so it is left out."""
    try:
        lines = git("show", f"{revision}:{path}").splitlines()
    except subprocess.CalledProcessError:
        return None
    return [line for line in lines if not line.startswith("package ")]


def main():
    legacy = sys.argv[1]
    pairs = dict(PAIRS)
    for name in files_in("HEAD", MAIN_LANG) | files_in(legacy, LEGACY_LANG):
        pairs[MAIN_LANG + name] = LEGACY_LANG + name

    different = 0
    for main_path, legacy_path in sorted(pairs.items()):
        ours, theirs = content("HEAD", main_path), content(legacy, legacy_path)
        if ours is None or theirs is None or ours != theirs:
            different += 1
            # GitHub shows lines that start with ::warning on the page of the pull request.
            print(f"::warning file={main_path}::Not the same as {legacy_path} on legacy-forge. "
                  "Make the change on both branches.")
    print(f"{len(pairs)} files compared, {different} different")
    return 1 if different else 0


if __name__ == "__main__":
    sys.exit(main())
