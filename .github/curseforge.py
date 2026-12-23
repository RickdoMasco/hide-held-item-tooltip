"""Uploads the jars of a GitHub release to CurseForge.

Usage: curseforge.py <folder with the jars> <changelog file> [--dry-run]
The token comes from CURSEFORGE_TOKEN; a dry run works without it. CurseForge has no way to ask which files are
already there, so a second run uploads them again: after a failed run leave out the jars that made it.
"""
import json
import os
import re
import sys
import urllib.error
import urllib.request
import uuid
from pathlib import Path

API = "https://minecraft.curseforge.com/api"
PROJECT = 1896717
LOADERS = {"fabric": "Fabric", "forge": "Forge", "gtnh": "Forge", "neoforge": "NeoForge"}
JAR = re.compile(r"hhitmod-(?P<mod>[^+]+)\+(?P<minecraft>[\d.]+)(?:-(?P<loader>forge|gtnh|neoforge))?\.jar")


def minecraft_versions(minecraft, loader):
    """One jar can run on several Minecraft versions. The old Forge versions are not on this branch and have one each."""
    folder = minecraft if loader == "fabric" else f"{minecraft}-{loader}"
    properties = Path("versions", folder, "gradle.properties")
    if properties.is_file():
        return re.search(r"^game_versions=(.+)$", properties.read_text(encoding="utf-8"), re.M)[1].split()
    return [minecraft]


def file_data(jar, changelog):
    match = JAR.fullmatch(jar.name)
    if not match:
        sys.exit(f"Unexpected file name: {jar.name}")
    minecraft, loader = match["minecraft"], match["loader"] or "fabric"
    data = {
        "changelog": changelog,
        "changelogType": "markdown",
        "displayName": f"HHIT {match['mod']} for "
                       + (f"GT New Horizons ({minecraft})" if loader == "gtnh" else f"{LOADERS[loader]} {minecraft}"),
        "gameVersionNames": [*minecraft_versions(minecraft, loader), LOADERS[loader], "Client"],
        "releaseType": "release",
    }
    if loader == "fabric":
        data["relations"] = {"projects": [
            {"slug": "fabric-api", "type": "requiredDependency"},
            {"slug": "modmenu", "type": "optionalDependency"},
        ]}
    elif loader == "gtnh":
        data["relations"] = {"projects": [{"slug": "unimixins", "type": "requiredDependency"}]}
    return data


def upload(data, jar):
    boundary = uuid.uuid4().hex
    body = (
        f'--{boundary}\r\nContent-Disposition: form-data; name="metadata"\r\nContent-Type: application/json\r\n\r\n'
        f'{json.dumps(data)}\r\n'
        f'--{boundary}\r\nContent-Disposition: form-data; name="file"; filename="{jar.name}"\r\n'
        "Content-Type: application/java-archive\r\n\r\n"
    ).encode() + jar.read_bytes() + f"\r\n--{boundary}--\r\n".encode()
    call = urllib.request.Request(f"{API}/projects/{PROJECT}/upload-file", data=body, headers={
        "User-Agent": "hhit-publish",
        "X-Api-Token": os.environ["CURSEFORGE_TOKEN"],
        "Content-Type": f"multipart/form-data; boundary={boundary}",
    })
    try:
        with urllib.request.urlopen(call, timeout=60) as response:
            return json.load(response)["id"]
    except urllib.error.HTTPError as error:
        sys.exit(f"CurseForge refused {jar.name}: {error.code} {error.read().decode(errors='replace')[:500]}")


def main():
    jars = sorted(Path(sys.argv[1]).glob("*.jar"))
    changelog = Path(sys.argv[2]).read_text(encoding="utf-8")
    if not jars:
        sys.exit("No jars found")
    # Check every name before the first upload, so a wrong one does not leave the release half uploaded.
    files = [(file_data(jar, changelog), jar) for jar in jars]
    for data, jar in files:
        if "--dry-run" in sys.argv:
            print(jar.name, json.dumps({**data, "changelog": "..."}))
        else:
            print("uploaded:", jar.name, upload(data, jar), flush=True)


main()
