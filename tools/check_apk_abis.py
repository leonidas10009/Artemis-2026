#!/usr/bin/env python3
"""Fail if an APK contains native libraries for non-ARM ABIs.

Artemis 2026 only ships arm64-v8a and armeabi-v7a. This is used by CI to
verify the APKs produced by assembleNonRoot_gameRelease, even though those
unsigned builds are not exported to the Release folder.

Usage:
    python tools/check_apk_abis.py app/build/outputs/apk/nonRoot_game/release
    python tools/check_apk_abis.py path/to/file.apk path/to/another.apk
"""

from __future__ import annotations

import argparse
import sys
import zipfile
from pathlib import Path

ALLOWED_ABIS = {"arm64-v8a", "armeabi-v7a"}


def apk_abis(path: Path) -> set[str]:
    abis: set[str] = set()
    with zipfile.ZipFile(path) as archive:
        for info in archive.infolist():
            if info.filename.startswith("lib/"):
                parts = info.filename.split("/")
                if len(parts) > 2:
                    abis.add(parts[1])
    return abis


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument(
        "paths",
        nargs="+",
        type=Path,
        help="APK files or directories containing APKs",
    )
    args = parser.parse_args()

    apks: list[Path] = []
    for path in args.paths:
        if path.is_dir():
            apks.extend(sorted(path.rglob("*.apk")))
        elif path.is_file():
            apks.append(path)
        else:
            print(f"Path not found: {path}", file=sys.stderr)
            return 1

    if not apks:
        print("No APKs found", file=sys.stderr)
        return 1

    errors: list[str] = []
    for apk in apks:
        abis = apk_abis(apk)
        unsupported = abis - ALLOWED_ABIS
        print(f"{apk.name:50} {', '.join(sorted(abis)) or '(none)'}")
        if not abis:
            errors.append(f"{apk.name}: no native libraries")
        if unsupported:
            errors.append(f"{apk.name}: unsupported ABIs {sorted(unsupported)}")

    if errors:
        print("\nAPK ABI verification FAILED:", file=sys.stderr)
        for error in errors:
            print(f"  - {error}", file=sys.stderr)
        return 1

    print(f"\nOK: {len(apks)} APKs are ARM-only.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
