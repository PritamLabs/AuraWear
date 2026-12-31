<div align="center">

# Aura Wear

### Your watch. Your data. Your experience.

An independent, open-source Android companion for **Fastrack Optimus 2 Pro**, built by **PritamLabs**.

[![Verify](https://github.com/PritamLabs/AuraWear/actions/workflows/verify.yml/badge.svg)](https://github.com/PritamLabs/AuraWear/actions/workflows/verify.yml)
[![License: GPL-3.0-only](https://img.shields.io/badge/license-GPL--3.0--only-8B5CF6)](LICENSE)
![Android](https://img.shields.io/badge/Android-12%2B-3DDC84)
![Source](https://img.shields.io/badge/source-0.1.56%20experimental-8B5CF6)

[Features](#features) · [Compatibility](#compatibility) · [Download](#download) · [Roadmap](#roadmap) · [Build and test](#build-and-test) · [Contribute](CONTRIBUTING.md)

</div>

Aura Wear explores local-first smartwatch interoperability over Bluetooth Low Energy (BLE), combining personal health history, device tools and expressive watch-face design in one Android app. It is independent of the manufacturer and does not include the manufacturer's APK.

> [!IMPORTANT]
> Aura Wear is experimental. Recent source changes require physical watch validation. The archived APK is not the latest source build.

## Features

| Area | Capabilities |
| --- | --- |
| Health | Saved activity, heart rate, SpO₂, sleep and experimental stress readings; local history and trends |
| Connectivity | BLE pairing, reconnect handling, scheduled reads and battery refresh |
| Watch faces | 100 animated phone-preview presets (50 Crown and 50 Digital), custom artwork, PNG and MP4 export |
| A9504 experiments | Native digital clock on custom backgrounds; experimental ten-frame motion transfer |
| Wrist tools | Walk sessions, reminders, test alerts and manual clock sync |
| Interface | Material 3, violet glass navigation, live previews and reduced-motion support |
| Privacy | Local per-watch records, diagnostic guidance and explicit confirmation for destructive face operations |

## Roadmap

**Our vision:** Build a reliable, privacy-conscious, independent smartwatch companion that gives users more control over their wearable experience.

| Horizon | Planned direction |
| --- | --- |
| Foundation | Master Optimus 2 Pro compatibility; validate BLE sessions, reconnect, background health sync, battery refresh and signed updates on real hardware. |
| Health & automation | Improve activity, sleep and stress history, analytics, notification controls, time and weather sync, and reliable background scheduling. |
| Creative tools | Expand the watch-face studio, validate native animated and analog faces, and improve safe installation and replacement workflows. |
| Device controls | Investigate crown and lower-button customization, including a calculator shortcut, where supported by the device protocol. |
| Broader ecosystem | Extend compatibility to additional Fastrack models first, then explore other smartwatch families through verified device profiles. |
| Long-term quality | Refine accessibility, Material 3 motion, performance, battery efficiency, data portability, automated tests and contributor documentation. |

> These are development goals, not release promises. Device capabilities, protocol research and physical testing determine feasibility. Stability and data integrity take priority over feature count; unsupported functionality will not be advertised as working.

## Compatibility

- Android 12 or later; application ID: `in.aurawear.lab`.
- Target: Fastrack Optimus 2 Pro (FT_A9504 / FT_38153; model 564, protocol 801).
- Other BLE devices can be explored using standard read-only characteristics; full control is not claimed.
- Physical validation of recent features remains pending. Native analog hands are phone-preview only.

## Download

| Channel | Version | Status |
| --- | --- | --- |
| Source | 0.1.56 | Experimental |
| Archived test APK | [0.1.24](https://github.com/PritamLabs/AuraWear/releases/download/v0.1.24/AuraWear-0.1.24.apk) | Older test build |

[All releases](https://github.com/PritamLabs/AuraWear/releases) · [Checksums](docs/APK-SHA256SUMS) · [Signature verification](docs/release.md) · [Report a bug](https://github.com/PritamLabs/AuraWear/issues/new/choose)

> **Experimental software:** The archived APK uses a test certificate. Recent source versions are not represented by that APK. Keep important records separately. A failed watch-face replacement can permanently remove the previous face; there is no rollback. Use a disposable slot for experiments.

## Latest development

**0.1.56 — Experimental A9504 motion transfer.** Faces → Crown or Digital → Try motion on watch builds a WF package containing ten 466 px frames, a frame index and a live digital clock. Playback and timing require physical validation. Crown hands remain phone-only; MP4 export is separate. No automatic still retry is performed.

Recent updates introduced native-clock gallery stills, ARGB clock colour handling, violet glass navigation and 100 animated phone-preview presets.

[Detailed development history (0.1.25–0.1.56)](https://github.com/PritamLabs/AuraWear/blob/abd2e8e73e14db442570c58d11d9ab3d38c8c8b0/README.md#development-status) · [Commit history](https://github.com/PritamLabs/AuraWear/commits/main/)

## Roadmap

Our vision is to build a reliable, privacy-conscious smartwatch companion, starting with deep support for Fastrack Optimus 2 Pro before expanding to other compatible devices.

| Priority | Planned direction |
| --- | --- |
| Foundation | Validate BLE interoperability on physical hardware, improve reconnect reliability, battery efficiency and background health sync |
| Health & fitness | Improve saved stress and sleep accuracy, activity trends, record continuity and safe local data migration |
| Watch faces | Validate animated A9504 transfers, investigate native analog hands and improve custom face installation and recovery |
| Smart automation | Explore reliable notification forwarding, time and weather synchronization, and supported wrist automation |
| Device controls | Investigate crown and lower-button customization, including calculator access where the watch protocol permits it |
| Experience | Refine Material 3, Liquid Glass navigation, accessibility, responsive animations and performance |
| Expansion | Add independently validated Fastrack models, then explore other smartwatch families |
| Release quality | Publish reproducible verification guidance, compatible signed APKs, checksums and hardware-tested releases |

> [!NOTE]
> These are development goals, not currently supported features or guaranteed release dates. Hardware capabilities, protocol compatibility and real-device testing determine what can ship. Reliability and user data safety take priority over feature count.

## Health history

Open Fitness → History → View saved readings. Choose a metric and use Older readings to browse the full local list. Each entry compares with the previous save for the same watch and metric, including across pages. Step counts from different dates are separate totals. A failed sync retains the last valid saved reading with its date; it does not establish a fresh measurement. Reconnecting cannot import another installation’s private database. Keep older apps and their data until migration is available.

## Interface archive

<details>
<summary>View historical screenshots and navigation reference</summary>


<p>
  <img src="docs/screens/Watch.png" width="31%" alt="My watch on a fresh installation">
  <img src="docs/screens/Fitness.png" width="31%" alt="Fitness sync controls">
  <img src="docs/screens/Alerts.png" width="31%" alt="Notification forwarding options">
</p>

Historical 0.1.24 screenshots, captured on an Android 14 emulator without a paired watch; they do not represent the latest interface. [Settings](docs/screens/Settings.png) · [Connection lab](docs/screens/Lab.png) · [Release notes](docs/0.1.24.md)


| Tab | What you can do |
| --- | --- |
| Watch | Check battery and connection status, locate the watch and inspect calling setup. |
| Fitness | Sync stored readings and browse per-watch history. Sleep duration has a separate read command. |
| Alerts | Send a fixed test alert. |
| Settings | Adjust supported watch controls after pairing. |
| Lab | Find your watch, confirm its identity and diagnose the Bluetooth connection. |

</details>

See [device notes](docs/earlier-notes.md) for pairing behavior and known limitations.

## Getting started

- Only install a matching signed update over the existing app. The application ID is `in.aurawear.lab`. Do not uninstall or clear storage to solve an update error.
- On first use, open Lab and select your own watch. Android Bluetooth calling is separate from the BLE data link.
- In Fitness, choose **Sync health** for activity, heart rate, SpO₂ and stress. Use **Read sleep duration** separately. **Read saved stress** reads the most recent usable entry from a watch response. It does not start a sensor.
- Consecutive identical snapshots are skipped. History is private to the installation, indexed by watch address. The watch record date and phone save time have different meanings. App data and personal measurements are not in this repository.

## Build and test

For a quick check on Linux, install Python 3 and JDK 17 or 21. The first command runs Java suites and simulations covering Bluetooth sessions, persistence and SQLite history. The second checks archived APKs.

```sh
bash tests/local.sh
python3 tests/archive.py
```

### Android build

Use Linux with Bash, zip, Python 3, JDK 17 including keytool, Android SDK platform 35 and Build Tools 35.0.0. Set ANDROID_HOME to the SDK directory. Alternatively set BUILD_TOOLS to the build tools directory and ANDROID_JAR to the platform jar. The workspace fallback uses sibling android-15 and android-35 folders.

```sh
bash test.sh
```

This runs the local tests, compiles Java and resources, packages the APK and verifies its signature. No Gradle or vendor APK is needed. The local test output is out/emulator-only.apk. Never distribute it. To build without running tests, use bash build.sh.

**Signing matters.** Fresh builds generate a new local test key. A different signing certificate cannot update the installed test app. Run `bash build.sh update` to produce the versioned update APK in `out/` and its checksum. A certificate mismatch stops the build. Use a protected copy of the 0.1.25 release PKCS12 with AURA_KEYSTORE and AURA_STORE_PASS in your local environment for compatible updates. Do not commit the key or password. Check the installed-build signer fingerprint against docs/continuity.md before distributing. The old test certificate is archived for reference.

## Architecture

- Main, Face, GlassPager and Swipe implement the interface. AudioPanel monitors Android call profiles.
- WatchLink owns the foreground connection, retries and notification delivery. TgSession serializes requests. Health and Metric parse and format readings. HealthLog stores successful snapshots.
- WatchSettings contains the user-confirmed controls. Relay and AlertStore are historical sources excluded from the current APK.
- tests contains Java fixtures, simulated GATT tests and a SQLite reopen test. See [continuity notes](docs/continuity.md) and [historical notes](docs/earlier-notes.md).

## Validation and limitations

Status, stored SpO₂, heart rate, activity and calling worked in earlier device tests. Saved stress readings remain experimental. Check a fresh result on the watch, sync twice and confirm changed records after reopening. If the watch has no saved stress value, the app does not fabricate a score. This app does not perform firmware updates, resets, or full watch backups.

## Privacy and security

The app stores history on the phone. Treat copied Bluetooth reports as private. Read [security and privacy](SECURITY.md) before sharing diagnostic information.

## Contributing

Device compatibility reports, reproducible bug reports, documentation improvements and tested patches are welcome. Include the app version, watch model, firmware version if known, expected behavior and actual behavior. Remove personal readings and identifiers from diagnostics.

[Contributor guide](CONTRIBUTING.md) · [Open an issue](https://github.com/PritamLabs/AuraWear/issues/new/choose) · [Release checklist](docs/release.md)

## License and credits

Copyright 2026 PritamLabs. Aura Wear is free software distributed under the [GNU General Public License, version 3 only](LICENSE) (SPDX `GPL-3.0-only`), without warranty. Product names belong to their respective owners. The [interoperability notes](docs/earlier-notes.md) describe how device behavior was investigated. The manufacturer’s app is excluded from this repository.

<div align="center">

**Aura Wear · PritamLabs**

Independent development. Open source. Built for interoperability.

</div>
