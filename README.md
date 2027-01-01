<div align="center">

# Aura Wear

**An Android companion for the Fastrack Optimus 2 Pro**

[![Verify](https://github.com/PritamLabs/AuraWear/actions/workflows/verify.yml/badge.svg?branch=main)](https://github.com/PritamLabs/AuraWear/actions/workflows/verify.yml)
[![Pre-release](https://img.shields.io/badge/pre--release-0.1.70-BE9DFB)](https://github.com/PritamLabs/AuraWear/releases/tag/v0.1.70)
![Android 12 and newer](https://img.shields.io/badge/Android-12%2B-8AE9BD)
[![GPL version 3 only](https://img.shields.io/badge/license-GPL--3.0--only-9984CE)](LICENSE)

<p>
  <img src="docs/motion/Phoenix.webp" width="23%" alt="Phoenix, gold clock above fiery wings">
  <img src="docs/motion/Mahadev.webp" width="23%" alt="Mahadev, ice-blue time below the portrait">
  <img src="docs/motion/Bamboo.webp" width="23%" alt="Bamboo, waving panda with a mint clock">
  <img src="docs/motion/Ronin.webp" width="23%" alt="Ronin, peach clock over an eclipse">
</p>

[**Download the signed APK**](https://github.com/PritamLabs/AuraWear/releases/download/v0.1.70/AuraWear-0.1.70.apk) · [Release notes](docs/0.1.70.md) · [Set up your watch](#connect-your-watch) · [Build and test](#build-and-test)

</div>

Explore 103 watch faces, put your own photos on the dial and keep activity history on your phone. Aura Wear connects over Bluetooth Low Energy and works offline. The four loops above show decoded animation frames with a sample clock. Actual playback depends on the watch firmware.

> [!IMPORTANT]
> **0.1.70 is an experimental release.** The only supported watch is the Fastrack Optimus 2 Pro. Classic three-hand installation still needs a compatible original layout and testing on a physical watch.

## Choose a face

<p align="center">
  <img src="docs/screens/Store.png" width="31%" alt="Digital gallery with Phoenix, Mahadev, Night Drive and Bamboo">
  <img src="docs/screens/Live.png" width="31%" alt="Phoenix preview, face editor and Install animation button">
  <img src="docs/screens/Crown.png" width="31%" alt="Moonrise with classic hands and the separate Four dials option">
</p>

Go to **Settings → Face store**. The gallery has 53 Digital and 50 Crown designs. A star saves a favourite in **My Watch faces**. Existing bookmarks still open the ten designs retired from Explore.

| Design | What you can change | What you need |
| --- | --- | --- |
| [Ten new digital faces](docs/0.1.69.md) | Crop, clock size, position, colour and minute markers | Built-in layouts. No ZIP required. |
| Custom photo | Picture, framing and clock colour | A camera shot, a selected image or studio art |
| Crown · Classic | Animated background with the original layout’s three hand layers | A compatible file already tested on this watch. Without it the phone preview still works. |
| Crown · Four dials | Four live pointers that represent the four time digits | Select **Preview Four dials** explicitly. No ZIP required. |

**Digital** uses ten 466 × 466 frames per scene. The watch draws the time separately. Open **Edit face** to adjust one design or **Restore matched settings** to recover its defaults. If the watch shows the wrong time, check **Settings → Watch date & time**.

**Classic** opens a local file check on the first **Install animation** tap. The check can reject broken or digital layouts. It cannot verify that the hands move. The app keeps a confirmed layout privately per watch and never converts a Classic selection to digits. [See the limits and test procedure](docs/classic.md).

**Before a transfer**, check the selected slot ID. Prefer an empty slot. Confirming a replacement removes the previous face first, so an interrupted transfer can leave the slot empty.

## Connect your watch

<p align="center">
  <img src="docs/screens/Home.png" width="31%" alt="Home dashboard and quick actions">
  <img src="docs/screens/Device.png" width="31%" alt="Device connection, gallery and optional alerts">
  <img src="docs/screens/Connect.png" width="31%" alt="Watch search and Bluetooth diagnostics">
</p>

1. Download **AuraWear-0.1.70.apk** from the [release assets](https://github.com/PritamLabs/AuraWear/releases/tag/v0.1.70). Install the APK from your Android file manager. Builds signed with the release key since 0.1.25 can update in place. If Android reports a signature conflict, preserve the installed app and its data. [Check the signing identity](docs/release.md).
2. Open **Connect** and scan for your own Optimus 2 Pro. Confirm the device before pairing. Bluetooth calling uses a separate connection.
3. Open **Fitness → Sync health** for saved activity, heart rate, oxygen and stress readings. Sleep duration has its own read command. History compares successive saves on the same watch and retains the last valid values after a failed read.
4. Open **Device** to choose optional app alerts, quick replies and weather alerts. All three start off. Connecting and installing faces work without notification access.

<details>
<summary>More screens from the Android 14 emulator</summary>

<p align="center">
  <img src="docs/screens/Studio.png" width="31%" alt="Watch face studio with clock controls">
  <img src="docs/screens/Photo.png" width="31%" alt="Photo face preview with clock colour and position">
  <img src="docs/screens/Settings.png" width="31%" alt="Settings with face store, time and motion options">
</p>
<p align="center">
  <img src="docs/screens/Fitness.png" width="31%" alt="Fitness tools before the first sync">
  <img src="docs/screens/Alerts.png" width="31%" alt="Walk mode and wrist reminders">
  <img src="docs/screens/FourDials.png" width="31%" alt="Four dials preview">
</p>

Captured on a clean emulator without a paired device or personal measurements. [Classic setup](docs/screens/ClassicSetup.png) · [Custom faces](docs/screens/Custom.png) · [Framing](docs/screens/Frame.png)

</details>

## Build and test

Use Linux, Python 3 and JDK 17 or 21. The local suites cover session recovery, history, file validation and simulated Bluetooth transfers.

```sh
bash tests/local.sh
python3 tests/archive.py
python3 tests/permissions.py
```

For Android builds install SDK platform 35, Build Tools 35.0.0, Bash, zip, unzip and curl. Set `ANDROID_HOME` to the SDK directory, or set `ANDROID_JAR` and `BUILD_TOOLS` directly. Run `bash test.sh` to test, compile, align and verify `out/emulator-only.apk`. That build uses a disposable key. Release signing stays outside CI. The [verification workflow](.github/workflows/verify.yml) also checks in-place upgrades, renders 113 designs including saved legacy IDs and captures the Android 14 screens.

## Privacy and project direction

History is local to the app and watch. Reconnecting cannot recover another installation’s private data. Review [privacy and reporting](SECURITY.md) before sharing diagnostics. The app does not perform firmware updates, factory resets or full watch backups.

PritamLabs is building support for more watches through separate, tested device profiles. Please include the app version, watch model, firmware and reproduction steps in [bug reports](https://github.com/PritamLabs/AuraWear/issues/new/choose).

[Contributor guide](CONTRIBUTING.md) · [Device notes](docs/earlier-notes.md) · [Maintainer notes](docs/continuity.md) · [Release checks](docs/release.md)

Created by **Pritam Shil · PritamLabs**. Copyright 2026–2027 PritamLabs. Released under the [GNU General Public License, version 3 only](LICENSE) without warranty. Aura Wear is an independent project. Product names belong to their respective owners.
