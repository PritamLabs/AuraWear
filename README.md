<div align="center">

# Aura Wear

**An Android companion for the Fastrack Optimus 2 Pro**

[![Verify](https://github.com/PritamLabs/AuraWear/actions/workflows/verify.yml/badge.svg?branch=main)](https://github.com/PritamLabs/AuraWear/actions/workflows/verify.yml)
[![Pre-release](https://img.shields.io/badge/pre--release-0.1.74-BE9DFB)](https://github.com/PritamLabs/AuraWear/releases/tag/v0.1.74)
![Android 12 and newer](https://img.shields.io/badge/Android-12%2B-8AE9BD)
[![GPL version 3 only](https://img.shields.io/badge/license-GPL--3.0--only-9984CE)](LICENSE)

<p>
  <img src="docs/motion/Phoenix.webp" width="23%" alt="Phoenix, gold clock above fiery wings">
  <img src="docs/motion/ScarletSky.webp" width="23%" alt="Scarlet Sky, a traveller under a red moon">
  <img src="docs/motion/PrismEyes.webp" width="23%" alt="Prism Eyes, colour-shifting eyes under a mint clock">
  <img src="docs/motion/PetalMoon.webp" width="23%" alt="Petal Moon, cherry blossoms and birds in flight">
</p>

[**Download the signed APK**](https://github.com/PritamLabs/AuraWear/releases/download/v0.1.74/AuraWear-0.1.74.apk) · [Release notes](docs/0.1.74.md) · [Set up your watch](#connect-your-watch) · [Build and test](#build-and-test)

</div>

Explore 106 watch faces, put your own photos on the dial and keep activity history on your phone. Aura Wear connects over Bluetooth Low Energy and works offline. The four loops above show decoded Fluid frames with a sample clock. Actual playback depends on the watch firmware.

> [!IMPORTANT]
> **0.1.74 is an experimental release.** The only supported watch is the Fastrack Optimus 2 Pro. The built-in Crown option uses four pointers. Single-centre Classic hands remain a phone preview on a clean install. The faster watch timing still needs hardware testing.

## Choose a face

<p align="center">
  <img src="docs/screens/Store.png" width="31%" alt="Digital gallery with Phoenix, Scarlet Sky, Prism Eyes and Petal Moon">
  <img src="docs/screens/Live.png" width="31%" alt="Phoenix preview, face editor and Install animation button">
  <img src="docs/screens/FourDials.png" width="31%" alt="Moonrise with four pointers and the Install animation action">
</p>

Go to **Settings → Face store**. The gallery has 56 Digital and 50 Crown designs. A star saves a favourite in **My Watch faces → Saved & recent**. Existing bookmarks still open the ten designs retired from Explore.

| Design | What you can change | What you need |
| --- | --- | --- |
| [13 digital faces with automatic framing](docs/0.1.72.md) | Framing, size, position, colour, lighting and motion | Tap **Edit face** to change one design |
| Crown · Four dials | Animated background and live hour and minute pointers | Tap **Install animation** for the built-in version |
| Crown · Classic | Three hands with one pivot | Phone preview on a clean install. A layout previously confirmed for this watch stays available. |
| Custom photo | Picture, framing and clock colour | A camera shot, a selected image or studio art |

**No template file is needed.** Aura Wear builds all seven clock layouts offline. The watch draws the time independently. **Clock light** adds a moving gradient to the clock on the phone and a reflection behind the fixed-colour clock on the watch. **Fitted** framing adjusts the image to the subject and clock position. Use **Restore matched settings** to reset just the open design.

**Playback speed** is saved per face. Open **Edit face**, **Clock & markers** or **Playback** to compare the options. **Preview watch timing** simulates the frame intervals on the phone. Install the face again to change the speed on your watch.

| Mode | Frames per loop | Requested interval | When to use it |
| --- | ---: | ---: | --- |
| Smooth | 16 | 100 ms | Start here for a balance of motion and detail |
| Fluid | 20 | 80 ms | Try a smoother loop if the watch can keep up |
| Original | 10 | 200 ms | Try this if you see skips or lost detail |
| Compact | 10 | 200 ms | Send less data at the cost of some detail |

**Four dials** shows two hour digits above two minute digits. Each pointer moves clockwise from zero at the top. Choose **Preview classic hands** to see the phone version with three hands. [How Crown works](docs/classic.md).

## Manage installed faces

Open **Settings → Face store → My Watch faces → On watch**. Look for the active face, how many spaces are free and when Aura last checked the watch. Tap **Refresh** if you just changed faces on the watch or in another app.

<p align="center">
  <img src="docs/manager/Space.png" width="31%" alt="Four of five spaces in use with a manageable photo">
  <img src="docs/manager/Full.png" width="31%" alt="Full watch with a custom photo and Prism Eyes">
  <img src="docs/manager/Offline.png" width="31%" alt="Last synced list with editing disabled while offline">
</p>

*Android 14 previews with simulated watch lists and sample artwork.* Pictures come from this phone. A clock symbol means Aura has no image for that face. Changes made elsewhere can leave an old picture in place. Check the artwork on your watch before deleting it.

- **Add an animation.** Tap **Install animation**. Aura chooses free space automatically when the watch reports a suitable opening. An existing animation or a previous refusal can require a separate decision.
- **Change a face.** Tap a card marked **Manage**. Choose **Replace** to pick new artwork or **Delete** to remove just that face. Both operations require confirmation. Switch away from the active face on the watch first and refresh the list.
- **Keep a face.** Cancel the confirmation. Replacing a face deletes the old copy first. If the upload fails, Aura cannot restore it. The offline list is read only.

### If the watch declines an animation with code 6

Tap **Try Compact in free space**. Aura builds a smaller copy and checks the list twice. This action preserves your saved speed and cannot remove another face. If you closed the message, select **Playback speed → Compact** in the editor and tap **Install animation**. A previous refusal may show **Retry in free space**.

A free space can still be refused. A custom photo may also carry the animation flag. The watch gives no specific reason with code 6. If the smaller copy also fails, keep your photo and use **Copy transfer report** to review the result. See [the manager notes](docs/0.1.74.md).

## Connect your watch

<p align="center">
  <img src="docs/screens/Home.png" width="31%" alt="Home dashboard and quick actions">
  <img src="docs/screens/Device.png" width="31%" alt="Device connection, gallery and optional alerts">
  <img src="docs/screens/Connect.png" width="31%" alt="Watch search and Bluetooth diagnostics">
</p>

1. Download **AuraWear-0.1.74.apk** from the [release assets](https://github.com/PritamLabs/AuraWear/releases/tag/v0.1.74). Install the APK from your Android file manager. Builds signed with the release key since 0.1.25 can update in place. If Android reports a signature conflict, preserve the installed app and its data. [Check the signing identity](docs/release.md).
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
  <img src="docs/screens/Crown.png" width="31%" alt="Classic phone preview with a return to Four dials">
</p>

Captured on a clean emulator without a paired device or personal measurements. [Install while disconnected](docs/screens/OfflineInstall.png) · [Custom faces](docs/screens/Custom.png) · [Framing](docs/screens/Frame.png)

</details>

## Build and test

Use Linux, Python 3 and JDK 17 or 21. The local suites cover session recovery, history, file validation and simulated Bluetooth transfers.

```sh
bash tests/local.sh
python3 tests/archive.py
python3 tests/permissions.py
```

For Android builds install SDK platform 35, Build Tools 35.0.0, Bash, zip, unzip and curl. Set `ANDROID_HOME` to the SDK directory, or set `ANDROID_JAR` and `BUILD_TOOLS` directly. Run `bash test.sh` to test, compile, align and verify `out/emulator-only.apk`. That build uses a disposable key. Release signing stays outside CI. The [verification workflow](.github/workflows/verify.yml) also checks in-place upgrades, renders 116 designs including saved legacy IDs and captures the Android 14 screens.

## Privacy and project direction

History is local to the app and watch. Reconnecting cannot recover another installation’s private data. Review [privacy and reporting](SECURITY.md) before sharing diagnostics. The app does not perform firmware updates, factory resets or full watch backups.

PritamLabs is building support for more watches through separate, tested device profiles. Please include the app version, watch model, firmware and reproduction steps in [bug reports](https://github.com/PritamLabs/AuraWear/issues/new/choose).

[Contributor guide](CONTRIBUTING.md) · [Device notes](docs/earlier-notes.md) · [Maintainer notes](docs/continuity.md) · [Release checks](docs/release.md)

Created by **Pritam Shil · PritamLabs**. Copyright 2026–2027 PritamLabs. Released under the [GNU General Public License, version 3 only](LICENSE) without warranty. Aura Wear is an independent project. Product names belong to their respective owners.
