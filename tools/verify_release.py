#!/usr/bin/env python3
"""Verify that the release APKs are ARM-only and generate Release/SHA256SUMS.txt.

Artemis 2026 targets Android ARM devices only (arm64-v8a and armeabi-v7a).
This script fails if an APK contains x86/x86_64 native libraries or if the
expected release files are missing.

Usage:
    python tools/verify_release.py
    python tools/verify_release.py --release-dir path/to/Release
"""

from __future__ import annotations

import argparse
import hashlib
import re
import sys
import zipfile
from pathlib import Path

ALLOWED_ABIS = {"arm64-v8a", "armeabi-v7a"}


def read_version(repo_root: Path) -> str:
    gradle = (repo_root / "app" / "build.gradle").read_text(encoding="utf-8")
    match = re.search(r'versionName\s+["\']([^"\']+)["\']', gradle)
    if not match:
        raise SystemExit("Could not find versionName in app/build.gradle")
    return match.group(1)


def apk_abis(path: Path) -> set[str]:
    abis: set[str] = set()
    with zipfile.ZipFile(path) as archive:
        for info in archive.infolist():
            if info.filename.startswith("lib/"):
                parts = info.filename.split("/")
                if len(parts) > 2:
                    abis.add(parts[1])
    return abis


def sha256(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest().upper()


def expected_abis(name: str) -> set[str] | None:
    if "arm64-v8a" in name:
        return {"arm64-v8a"}
    if "armeabi-v7a" in name:
        return {"armeabi-v7a"}
    if "universal" in name:
        return set(ALLOWED_ABIS)
    return None


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument(
        "--release-dir",
        type=Path,
        help="Release directory (default: <repo>/../../Release)",
    )
    args = parser.parse_args()

    repo_root = Path(__file__).resolve().parents[1]
    release_dir = args.release_dir or (repo_root.parents[1] / "Release")
    version = read_version(repo_root)

    required = [
        f"Artemis-{version}-arm64-v8a.apk",
        f"Artemis-{version}-armeabi-v7a.apk",
        f"Artemis-{version}-universal.apk",
        f"Artemis-{version}-lite-arm64-v8a.apk",
        f"Artemis-{version}-lite-armeabi-v7a.apk",
        f"Artemis-{version}-lite-universal.apk",
    ]

    errors: list[str] = []
    rows: list[tuple[str, int, str]] = []

    apks = sorted(release_dir.glob("*.apk"))
    if not apks:
        print(f"No APKs found in {release_dir}", file=sys.stderr)
        return 1

    for apk in apks:
        abis = apk_abis(apk)
        if not abis:
            errors.append(f"{apk.name}: no native libraries found")
            continue

        unsupported = abis - ALLOWED_ABIS
        if unsupported:
            errors.append(
                f"{apk.name}: unsupported ABIs {sorted(unsupported)}; "
                "Artemis 2026 is ARM-only"
            )

        expected = expected_abis(apk.name)
        if expected is not None and abis != expected:
            errors.append(
                f"{apk.name}: expected {sorted(expected)}, found {sorted(abis)}"
            )

        digest = sha256(apk)
        rows.append((apk.name, apk.stat().st_size, digest))

    missing = [name for name in required if not (release_dir / name).is_file()]
    for name in missing:
        errors.append(f"missing required release file: {name}")

    if errors:
        print("Release verification FAILED:", file=sys.stderr)
        for error in errors:
            print(f"  - {error}", file=sys.stderr)
        return 1

    sums_path = release_dir / "SHA256SUMS.txt"
    sums_path.write_text(
        "".join(f"{digest}  {name}\n" for name, _, digest in rows),
        encoding="utf-8",
    )

    print(f"Release directory: {release_dir}")
    print(f"Version: {version}")
    print(f"Allowed ABIs: {', '.join(sorted(ALLOWED_ABIS))}")
    print()
    print(f"{'APK':46} {'Size':>10}  SHA-256")
    for name, size, digest in rows:
        print(f"{name:46} {size:>10}  {digest}")
    print()
    print(f"OK: {len(rows)} APKs are ARM-only. Wrote {sums_path.name}.")
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
