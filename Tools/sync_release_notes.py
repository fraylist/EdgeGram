#!/usr/bin/env python3
"""Sync release notes from docs/release-notes.json to every place that shows them.

Edit docs/release-notes.json only. The newest entry (highest release at the top)
is used for the OTA manifest, the app changelog, README and the GitHub release body.

Usage:
    python Tools/sync_release_notes.py          regenerate all generated files
    python Tools/sync_release_notes.py --check  fail if any generated file is stale
"""
from __future__ import annotations

import json
import pathlib
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
SOURCE = ROOT / "docs" / "release-notes.json"
ASSET = ROOT / "TMessagesProj" / "src" / "main" / "assets" / "edge_changelog.json"
README = ROOT / "README.md"
CHANGELOG = ROOT / "docs" / "CHANGELOG.md"
RELEASE_NOTES = ROOT / "docs" / "RELEASE_NOTES.md"

README_START = "<!-- RELEASE_NOTES_START -->"
README_END = "<!-- RELEASE_NOTES_END -->"

RELEASE_TEMPLATE = """## 🎉 EdgeGram {version}

### 🆕 Что нового

{bullets}

### 📦 Какой файл скачивать

- **arm64** — для современных телефонов (64-бит), 45 МБ.
- **universal** — для старых 32-битных и на всякий случай, 95 МБ.

### 🔐 Как проверить

- Хэши файлов — в **`SHA256SUMS.txt`**
- Отпечаток сертификата — в **`CERTIFICATES.txt`**
- Подпись: **`CN=EdgeGram`**, SHA-256 `5a85ecbaafba76b8954c4e188d9a12d8dbde5f90f266f9101a267680f65ff54b`

### 🐞 Нашли баг?

Сообщите — без этого мы о нём не узнаем:

- в приложении: **Настройки → EdgeGram → Инструменты → Сообщить о баге**
- или в чате поддержки: https://t.me/EdgeGramChat
- или напрямую: https://github.com/fraylist/EdgeGram/issues

В сообщении укажите версию и что именно делали — так быстрее починим.
"""


def load_source() -> list[dict]:
    data = json.loads(SOURCE.read_text(encoding="utf-8"))
    releases = data.get("releases")
    if not isinstance(releases, list) or not releases:
        raise SystemExit("release-notes.json: releases must be a non-empty list")
    codes = []
    for item in releases:
        code = item.get("versionCode")
        version = item.get("version")
        en = item.get("en")
        ru = item.get("ru")
        if not isinstance(code, int) or not isinstance(version, str) or not version:
            raise SystemExit("release-notes.json: every release needs versionCode and version")
        if not isinstance(en, list) or not isinstance(ru, list) or not en or not ru:
            raise SystemExit(f"release-notes.json: {version} needs non-empty en and ru bullet lists")
        if len(en) != len(ru):
            raise SystemExit(f"release-notes.json: {version} has different en/ru bullet counts")
        codes.append(code)
    if codes != sorted(codes, reverse=True):
        raise SystemExit("release-notes.json: releases must be newest-first")
    return releases


def expected_version_code() -> int:
    gradle = ROOT / "gradle.properties"
    for line in gradle.read_text(encoding="utf-8").splitlines():
        if line.startswith("APP_VERSION_CODE="):
            return int(line.split("=", 1)[1].strip()) * 10 + 9
    raise SystemExit("gradle.properties: APP_VERSION_CODE not found")


def readme_block(latest: dict) -> str:
    bullets = "\n".join("- " + bullet for bullet in latest["en"])
    return (README_START + "\n"
            + f"## Release notes — {latest['version']}\n\n"
            + bullets + "\n\n"
            + "Older builds: [all releases](https://github.com/fraylist/EdgeGram/releases) "
            + "and the [in-app changelog](docs/CHANGELOG.md).\n"
            + README_END)


def build_outputs(releases: list[dict]) -> dict[pathlib.Path, str]:
    latest = releases[0]

    asset = {"schemaVersion": 1, "releases": releases}
    asset_text = json.dumps(asset, ensure_ascii=False, indent=2) + "\n"

    changelog_text = "\n".join("• " + bullet for bullet in latest["ru"]) + "\n"
    bullets = "\n".join("- " + bullet for bullet in latest["ru"])
    release_notes_text = RELEASE_TEMPLATE.format(version=latest["version"], bullets=bullets)

    readme_text = README.read_text(encoding="utf-8")
    start = readme_text.find(README_START)
    end = readme_text.find(README_END)
    if start < 0 or end < 0 or end < start:
        raise SystemExit("README.md: RELEASE_NOTES_START/END markers not found")
    readme_new = readme_text[:start] + readme_block(latest) + readme_text[end + len(README_END):]

    return {
        ASSET: asset_text,
        CHANGELOG: changelog_text,
        RELEASE_NOTES: release_notes_text,
        README: readme_new,
    }


def main() -> int:
    check = "--check" in sys.argv[1:]
    releases = load_source()
    expected = expected_version_code()
    if releases[0]["versionCode"] != expected:
        raise SystemExit(
            "release-notes.json: the newest versionCode %d does not match the app versionCode %d. "
            "Add the release notes for this build first." % (releases[0]["versionCode"], expected))
    outputs = build_outputs(releases)
    stale = []
    for path, text in outputs.items():
        old = path.read_text(encoding="utf-8") if path.exists() else None
        if old == text:
            continue
        if check:
            stale.append(str(path.relative_to(ROOT)))
        else:
            path.write_text(text, encoding="utf-8", newline="\n")
            print("updated", path.relative_to(ROOT))
    if check and stale:
        print("stale generated files: " + ", ".join(stale), file=sys.stderr)
        print("run: python Tools/sync_release_notes.py", file=sys.stderr)
        return 1
    print("release notes are in sync" if not stale else "release notes synced")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
