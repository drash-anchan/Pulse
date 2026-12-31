# Pulse

Pulse is a Kotlin Multiplatform music player for Android and Windows that combines Spotify and YouTube Music. Spotify supplies your
library, search, home feed and recommendations; the audio plays through YouTube Music. It is free:
no Spotify Premium, no YouTube Premium, no ads.

Pulse is a fork of [Meld](https://github.com/FrancescoGrazioso/Meld) by Francesco Grazioso, which is
itself built on [Metrolist](https://github.com/MetrolistGroup/Metrolist). All credit for the original player
goes to them. Like both, Pulse is licensed under **GPL-3.0** (see `LICENSE`): if you share the app, you
must share its source code too.

## Download Ready-to-Install Releases

Open the **[Releases](https://github.com/drash-anchan/Pulse/releases)** tab to download:
- **Android APK:** `Pulse-v1.0.0-debug.apk`
- **Windows EXE:** `Pulse-v1.0.0-windows-x64.zip` (extract and run `Pulse/Pulse.exe`)

## Build the APK & Windows EXE (no Android Studio needed)

1. Push this repository to GitHub (`drash-anchan/Pulse` or your own fork):
   ```bash
   cd Pulse
   git init -b main
   git add .
   git commit -m "Pulse: fork of Meld"
   git remote add origin https://github.com/YOUR-USERNAME/Pulse.git
   git push -u origin main
   ```
2. On GitHub, open **Actions**, enable workflows if asked, and run **Build APK** or **Build Windows EXE**.
3. When the run is green, download **`app-apk`** or **`pulse-windows-exe`** from **Artifacts** at the bottom.

The build also points the About page, GitHub links and the in-app updater at your repository automatically.

## Build locally (optional)

Android Studio (latest) with JDK 25, then:
```bash
git submodule update --init metroproto opusDecoder/src/main/jni/libopus   # or see .github/workflows/build-apk.yml
./gradlew :androidApp:assembleDebug
```
The APK appears in `androidApp/build/outputs/apk/debug/`.

## First run: play songs like Spotify

1. Open Pulse and finish onboarding.
2. Settings → Spotify → log in (it opens Spotify's own login page inside the app; no developer account needed).
3. Turn on **Use Spotify for Search** and **Use Spotify for Home**.
4. Optional: sign in to YouTube Music too for your YouTube likes and history.
5. Android settings → Apps → Pulse → Battery → **Unrestricted**, so background playback is not killed.

Search a song, tap it and it plays. Your Spotify playlists, liked songs and recommendations appear on Home.

## Change the name or package

```bash
python3 scripts/rebrand.py --name "New Name" --package com.yourname.newname
```

## Known limits

- **Account risk.** Spotify login uses Spotify's private web API. Spotify can restrict accounts that
  use unofficial clients; using a spare account is safer.
- **Not for the Play Store.** Streaming from YouTube Music this way breaks YouTube's terms, so apps
  like this are distributed as APKs only.
- **Discord Rich Presence** still uses Meld's Discord application ID (`DISCORD_APP_ID` in
  `androidApp/build.gradle.kts`); create your own at discord.com/developers to show "Pulse".
- **Debug build.** The workflow builds a debug APK (package `com.drash.pulse.debug`, label "Pulse Debug").
  It works normally; a release build needs your own signing key.

Pulse is not affiliated with Spotify, YouTube, Google or Meld. The original Meld README is in
`docs/UPSTREAM_README.md`.
