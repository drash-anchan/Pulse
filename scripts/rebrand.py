#!/usr/bin/env python3
"""Rebrand this Meld fork.

Usage:
  python3 scripts/rebrand.py --name Pulse --package com.drash.pulse [--repo yourname/Pulse]

What it changes:
  * Android applicationId and launcher label
  * every user-visible "Meld" in the app's strings (all languages)
  * user-agent / app-title strings sent to lyrics and AI services
  * GitHub links, the in-app updater and the About page repository link -> your fork (--repo)

What it keeps (on purpose):
  * Kotlin package names (com.metrolist.*, com.meld.*): internal only, renaming them gains nothing
  * credits to Meld (FrancescoGrazioso) and Metrolist: required by GPL-3.0
  * database/migration internals

Safe to run more than once: it rewrites from the current name to the new one.
"""
import argparse
import json
import pathlib
import re
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
STATE = ROOT / "scripts" / ".rebrand-state.json"
UPSTREAM = {"name": "Meld", "package": "com.meld.app", "repo": "FrancescoGrazioso/Meld"}

# Strings that describe the original Meld app itself (migration from an old Meld install).
KEEP_STRING_KEYS = {"onboarding_migration_description"}


def load_state():
    if STATE.exists():
        return json.loads(STATE.read_text())
    return dict(UPSTREAM)


def sub_file(path, pairs, regex=False):
    p = ROOT / path
    text = p.read_text(encoding="utf-8")
    new = text
    for old, rep in pairs:
        new = re.sub(old, rep, new) if regex else new.replace(old, rep)
    if new != text:
        p.write_text(new, encoding="utf-8")
        return 1
    return 0


def main():
    ap = argparse.ArgumentParser()
    ap.add_argument("--name", help="App name shown to users, e.g. Pulse")
    ap.add_argument("--package", help="Android application ID, e.g. com.drash.pulse")
    ap.add_argument("--repo", help="Your GitHub fork as owner/repo, e.g. drash-anchan/Pulse")
    a = ap.parse_args()

    cur = load_state()
    new = {
        "name": a.name or cur["name"],
        "package": a.package or cur["package"],
        "repo": a.repo or cur["repo"],
    }
    if not re.fullmatch(r"[A-Za-z][A-Za-z0-9 ]{0,29}", new["name"]):
        sys.exit("--name: letters, digits and spaces only, max 30 chars")
    if not re.fullmatch(r"[a-z][a-z0-9_]*(\.[a-z][a-z0-9_]*)+", new["package"]):
        sys.exit("--package must look like com.yourname.app (lowercase)")
    if not re.fullmatch(r"[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+", new["repo"]):
        sys.exit("--repo must look like owner/repo")

    changed = 0

    # 1. applicationId + launcher label
    changed += sub_file(
        "androidApp/build.gradle.kts",
        [
            (f'applicationId = "{cur["package"]}"', f'applicationId = "{new["package"]}"'),
            (f'manifestPlaceholders["appLabel"] = "{cur["name"]} Debug"',
             f'manifestPlaceholders["appLabel"] = "{new["name"]} Debug"'),
            (f'manifestPlaceholders["appLabel"] = "{cur["name"]}"',
             f'manifestPlaceholders["appLabel"] = "{new["name"]}"'),
        ],
    )

    # 2. user-visible strings, every language
    word = re.compile(r"(?:(?<=\\n)|(?<![A-Za-z0-9]))" + re.escape(cur["name"]) + r"(?![a-z0-9])")
    line_re = re.compile(r'(<string name="([^"]+)"[^>]*>)(.*?)(</string>)', re.S)
    for xml in ROOT.glob("shared/src/commonMain/composeResources/values*/strings.xml"):
        text = xml.read_text(encoding="utf-8")

        def fix(m):
            key, body = m.group(2), m.group(3)
            if key in KEEP_STRING_KEYS:
                return m.group(0)
            if key == "support_prompt_message" and xml.parent.name == "values":
                body = (f"{new['name']} is built on Meld and Metrolist. Support their developers: "
                        "tap someone to open their support page.")
                return m.group(1) + body + m.group(4)
            if key == "support_prompt_message":
                return m.group(0)  # translated text credits upstream; leave as is
            return m.group(1) + word.sub(new["name"], body) + m.group(4)

        out = line_re.sub(fix, text)
        if out != text:
            xml.write_text(out, encoding="utf-8")
            changed += 1

    # 3. identifiers sent to third-party services
    q = re.escape(cur["name"])
    for path in [
        "shared/src/commonMain/kotlin/com/metrolist/shared/api/lyrics/PaxsenixLyricsProvider.kt",
        "shared/src/commonMain/kotlin/com/metrolist/shared/api/lyrics/AiModelCatalog.kt",
        "shared/src/commonMain/kotlin/com/metrolist/shared/api/lyrics/LyricsTranslationClient.kt",
        "shared/src/desktopMain/kotlin/com/metrolist/shared/playback/ffmpeg/PipeWireAudioSink.kt",
    ]:
        changed += sub_file(
            path,
            [
                (rf'(header\("(?:User-Agent|X-Title)", )"{q}"\)', rf'\1"{new["name"]}")'),
                (rf'"application.name" to "{q}"', f'"application.name" to "{new["name"]}"'),
                (rf'pw_stream_new_simple\((.*?), "{q}",', rf'pw_stream_new_simple(\1, "{new["name"]}",'),
            ],
            regex=True,
        )

    # 4. GitHub links + updater -> your fork (credit line in AboutContent uses the handle, not the repo URL)
    for p in list(ROOT.glob("shared/src/**/*.kt")) + list(ROOT.glob("androidApp/src/**/*.kt")) + list(
        ROOT.glob("desktopApp/src/**/*.kt")
    ):
        if "Test" in p.name or "/test" in str(p):
            continue
        rel = p.relative_to(ROOT)
        changed += sub_file(
            rel,
            [
                (f"github.com/{cur['repo']}", f"github.com/{new['repo']}"),
                (f"api.github.com/repos/{cur['repo']}", f"api.github.com/repos/{new['repo']}"),
            ],
        )

    STATE.write_text(json.dumps(new, indent=2) + "\n")
    print(f"Rebranded {cur['name']} -> {new['name']}, {cur['package']} -> {new['package']}, "
          f"repo {cur['repo']} -> {new['repo']} ({changed} files changed)")


if __name__ == "__main__":
    main()
