#!/usr/bin/env python3
"""Verify Android string-resource translation completeness.

Checks:
  * every key in values/strings.xml exists in each values-*/strings.xml;
  * no extra/obsolete keys (reported as warnings);
  * format placeholders match the base string.

Strict locales are read from tools/translation_policy.json. Missing keys or
placeholder mismatches in a strict locale make the command exit non-zero, so CI
can gate releases without forcing partial locales to fail.
"""

from __future__ import annotations

import json
import re
import sys
import xml.etree.ElementTree as ET
from collections import Counter
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
RES = ROOT / "app" / "src" / "main" / "res"
POLICY = ROOT / "tools" / "translation_policy.json"
REPORT = ROOT / "translation-report.md"

PLACEHOLDER = re.compile(r"%(?:\d+\$)?[-#+0,(]*\d*(?:\.\d+)?[a-zA-Z%]")
HARDCODED_JAVA = re.compile(
    r'Toast\.makeText\([^,]+,\s*"|'
    r'\.setTitle\(\s*"|'
    r'\.setMessage\(\s*"|'
    r'\.setText\(\s*"'
)


def read_strings(path: Path) -> dict[str, str]:
    tree = ET.parse(path)
    result: dict[str, str] = {}
    for el in tree.getroot().findall("string"):
        name = el.get("name")
        if not name:
            continue
        result[name] = "".join(el.itertext())
    return result


def placeholders(text: str) -> Counter[str]:
    values = []
    for match in PLACEHOLDER.findall(text):
        if match == "%%":
            continue
        values.append(match)
    return Counter(values)


def normalize_locale(value: str) -> str:
    """Map BCP-47 zh-CN/zh-TW to the resource-directory form zh-rCN/zh-rTW."""
    parts = value.split("-")
    if len(parts) == 2 and parts[0] == "zh":
        return f"zh-r{parts[1]}"
    return value


def main() -> int:
    base = read_strings(RES / "values" / "strings.xml")
    policy = json.loads(POLICY.read_text(encoding="utf-8")) if POLICY.exists() else {}
    strict = set(policy.get("strict_locales", []))
    shipped = set(policy.get("shipped_locales", []))

    locale_dirs = sorted(
        p for p in RES.glob("values-*")
        if p.is_dir() and (p / "strings.xml").is_file()
    )

    lines = ["# Translation report", "", f"Base strings: **{len(base)}**", ""]
    lines += ["| Locale | Strings | Missing | Coverage | Placeholder issues | Status |",
              "|---|---:|---:|---:|---:|---|"]

    failed = False
    for directory in locale_dirs:
        locale = directory.name.removeprefix("values-")
        translated = read_strings(directory / "strings.xml")
        missing = sorted(set(base) - set(translated))
        extra = sorted(set(translated) - set(base))
        issues = []
        for key in set(base) & set(translated):
            if placeholders(base[key]) != placeholders(translated[key]):
                issues.append(key)
        coverage = 100.0 * (len(base) - len(missing)) / len(base) if base else 100.0
        is_strict = locale in strict
        status = "FAIL" if is_strict and (missing or issues) else ("strict" if is_strict else "partial")
        if is_strict and (missing or issues):
            failed = True
        lines.append(
            f"| `{locale}` | {len(translated)} | {len(missing)} | {coverage:.1f}% | "
            f"{len(issues)} | {status} |"
        )
        if missing and is_strict:
            lines.append("")
            lines.append(f"**{locale} missing ({len(missing)}):** " + ", ".join(missing[:40]))
        if issues and is_strict:
            lines.append("")
            lines.append(f"**{locale} placeholder issues ({len(issues)}):** " + ", ".join(issues[:40]))
        if extra:
            lines.append("")
            lines.append(f"**{locale} extra keys ({len(extra)}):** " + ", ".join(extra[:20]))

    lines += [
        "",
        "Strict locales: " + (", ".join(sorted(strict)) if strict else "(none)"),
        "Shipped locales: " + (", ".join(sorted(shipped)) if shipped else "(none)"),
        "",
        "Run with `python3 tools/check_translations.py`. Strict locales must be complete;",
        "partial locales are reported but are not shipped in the APK.",
    ]

    # Cross-check the language selector and per-app locale list against the
    # shipped set, so a locale cannot be selectable while being incomplete.
    arrays_path = RES / "values" / "arrays.xml"
    locales_path = RES / "xml" / "locales_config.xml"
    selector = set()
    if arrays_path.exists():
        arrays_root = ET.parse(arrays_path).getroot()
        for array in arrays_root.findall("string-array"):
            if array.get("name") == "language_values":
                selector = {item.text.strip() for item in array.findall("item") if item.text}
                selector.discard("default")
    selector = {normalize_locale(value) for value in selector}
    config_locales = set()
    if locales_path.exists():
        for loc in ET.parse(locales_path).getroot().findall("locale"):
            value = loc.get("{http://schemas.android.com/apk/res/android}name")
            if value:
                # locales_config uses BCP-47 (zh-CN); resource dirs use zh-rCN.
                config_locales.add(normalize_locale(value))
    selector_mismatch = selector != shipped
    config_mismatch = config_locales != shipped
    if selector_mismatch:
        lines.append("**Language selector mismatch:** selector=" + ", ".join(sorted(selector)) +
                     " shipped=" + ", ".join(sorted(shipped)))
        failed = True
    if config_mismatch:
        lines.append("**locales_config mismatch:** config=" + ", ".join(sorted(config_locales)) +
                     " shipped=" + ", ".join(sorted(shipped)))
        failed = True
    REPORT.write_text("\n".join(lines) + "\n", encoding="utf-8")
    print("\n".join(lines))
    print("\nResult: " + ("FAIL" if failed else "OK"))

    # Lightweight hardcoded-string audit; does not fail the build.
    hardcoded = []
    for path in (ROOT / "app" / "src" / "main" / "java").rglob("*.java"):
        for lineno, line in enumerate(path.read_text(encoding="utf-8", errors="replace").splitlines(), 1):
            if HARDCODED_JAVA.search(line):
                hardcoded.append(f"{path.relative_to(ROOT)}:{lineno}: {line.strip()}")
    if hardcoded:
        print("\nPotential hardcoded UI strings:")
        for item in hardcoded:
            print("  " + item)

    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())
