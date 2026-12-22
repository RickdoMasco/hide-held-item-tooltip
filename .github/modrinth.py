"""Uploads the jars of the old versions to Modrinth.

Usage: modrinth.py <mod version> <folder with the jars> [--dry-run]
The token comes from MODRINTH_TOKEN. Versions that are already on Modrinth are skipped, so a failed run can be repeated.
"""
import json
import os
import sys
import urllib.request
import uuid
from pathlib import Path

API = "https://api.modrinth.com/v2"
PROJECT = "nBvzVYND"
UNIMIXINS = "ghjoiQAl"

# Modrinth lists both 1.7.10 files as "Forge 1.7.10" and offers the newest one first. The file for GT New Horizons
# is therefore uploaded before the normal one.
NAMES = ["1.7.10-gtnh", "1.7.10-forge", "1.8.9-forge", "1.12.2-forge", "1.16.5-forge"]


def version_data(mod_version, name, changelog):
    minecraft = name.split("-")[0]
    gtnh = name.endswith("-gtnh")
    return {
        "name": f"HHIT {mod_version} for " + (f"GT New Horizons ({minecraft})" if gtnh else f"Forge {minecraft}"),
        "version_number": f"{mod_version}+{name}",
        "changelog": changelog,
        "dependencies": [{"project_id": UNIMIXINS, "dependency_type": "required"}] if gtnh else [],
        "game_versions": [minecraft],
        "version_type": "release",
        "loaders": ["forge"],
        "featured": False,
        "project_id": PROJECT,
        "file_parts": ["file"],
        "primary_file": "file",
    }


def request(path, body=None, headers=None):
    call = urllib.request.Request(API + path, data=body, headers={"User-Agent": "hhit-publish", **(headers or {})})
    with urllib.request.urlopen(call, timeout=60) as response:
        return json.load(response)


def upload(data, jar):
    boundary = uuid.uuid4().hex
    body = (
        f'--{boundary}\r\nContent-Disposition: form-data; name="data"\r\nContent-Type: application/json\r\n\r\n'
        f'{json.dumps(data)}\r\n'
        f'--{boundary}\r\nContent-Disposition: form-data; name="file"; filename="{jar.name}"\r\n'
        "Content-Type: application/java-archive\r\n\r\n"
    ).encode() + jar.read_bytes() + f"\r\n--{boundary}--\r\n".encode()
    request("/version", body, {
        "Authorization": os.environ["MODRINTH_TOKEN"],
        "Content-Type": f"multipart/form-data; boundary={boundary}",
    })


def main():
    mod_version, folder = sys.argv[1], Path(sys.argv[2])
    dry_run = "--dry-run" in sys.argv
    changelog = Path("changelog", f"{mod_version}.md").read_text(encoding="utf-8")
    jars = {name: folder / f"hhitmod-{mod_version}+{name}.jar" for name in NAMES}
    missing = [jar.name for jar in jars.values() if not jar.is_file()]
    if missing:
        sys.exit("Missing: " + ", ".join(missing))

    published = {version["version_number"] for version in request(f"/project/{PROJECT}/version")}
    for name, jar in jars.items():
        data = version_data(mod_version, name, changelog)
        if data["version_number"] in published:
            print("already on Modrinth:", data["version_number"])
        elif dry_run:
            print(json.dumps({**data, "changelog": "..."}, indent=2))
        else:
            upload(data, jar)
            print("uploaded:", data["version_number"])


main()
