<div align="center">

# Aura Wear

An open-source Android smartwatch companion developed by **PritamLabs**.

Currently supports **Fastrack Optimus 2 Pro only**. Support for other smartwatch models and brands is planned for future updates.

[![Verify](https://github.com/PritamLabs/AuraWear/actions/workflows/verify.yml/badge.svg)](https://github.com/PritamLabs/AuraWear/actions/workflows/verify.yml)
[![License: GPL-3.0-only](https://img.shields.io/badge/license-GPL--3.0--only-8B5CF6)](LICENSE)
![Android](https://img.shields.io/badge/Android-12%2B-3DDC84)
![Source](https://img.shields.io/badge/source-0.1.69%20experimental-8B5CF6)

[Features](#features) · [Compatibility](#compatibility) · [Download](#download) · [Project direction](#project-direction) · [Build and test](#build-and-test) · [Contribute](CONTRIBUTING.md)

</div>

Aura Wear explores local-first smartwatch interoperability over Bluetooth Low Energy (BLE), combining personal health history, device tools and expressive watch-face design in one Android app. It is independent of the manufacturer and does not include the manufacturer's APK.

> [!IMPORTANT]
> Aura Wear is experimental. Recent source changes require physical watch validation. The archived APK is not the latest source build.

## Features

| Area | Capabilities |
| --- | --- |
| Health | Saved activity, heart rate, SpO₂, sleep and experimental stress readings; local history and trends |
| Connectivity | BLE pairing, reconnect handling, scheduled reads and battery refresh |
| Watch faces | 103 gallery designs (50 Crown and 53 Digital), custom artwork, PNG and MP4 export |
| A9504 experiments | Native digital clock on custom backgrounds; experimental ten-frame motion transfer |
| Wrist tools | Walk sessions, reminders, test alerts and manual clock sync |
| Interface | Material 3, violet glass navigation, live previews and reduced-motion support |
| Privacy | Local per-watch records, diagnostic guidance and explicit confirmation for destructive face operations |

## Compatibility

The motion editor targets the Fastrack Optimus 2 Pro (FT_A9504) and its 466 × 466 round display. Go to **Settings → Face store → Digital**. The first ten designs use local WebP frames with an independent digital clock. [See the editor and transfer notes](docs/0.1.69.md).

## Download

The [GitHub releases page](https://github.com/PritamLabs/AuraWear/releases) lists published APKs. Branch versions can be newer. Only install an update signed with the same release certificate. The archived 0.1.24 test build has a different signer.

## Project direction

Aura Wear aims to provide a single Android companion for smartwatches from different manufacturers, with an emphasis on device interoperability, customization and local data management.

Fastrack Optimus 2 Pro is the only currently supported model. Support for additional manufacturers and models is planned for future updates, subject to protocol compatibility and device testing.

Long-term development priorities include:

- Multi-brand device support through a modular integration architecture.
- Custom watch faces, including digital and analog layouts, animated artwork, fonts and colours.
- Device-specific customization of controls, complications and supported settings.
- Consistent health data management, notifications and synchronization across supported devices.

Compatibility and available features will vary by model and firmware. Universal support is the project's objective, not a claim of current compatibility.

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
- On first use, open Connect and select your own watch. Android Bluetooth calling is separate from the BLE data link.
- In Fitness, choose **Sync health** for activity, heart rate, SpO₂ and stress. Use **Read sleep duration** separately. **Read saved stress** reads the most recent usable entry from a watch response. It does not start a sensor.
- Consecutive identical snapshots are skipped. History is private to the installation, indexed by watch address. The watch record date and phone save time have different meanings. App data and personal measurements are not in this repository.

## Build and test

For a quick check on Linux, install Python 3 and JDK 17 or 21. The first command runs Java suites and simulations covering Bluetooth sessions, persistence and SQLite history. The second checks archived APKs.

```sh
bash tests/local.sh
python3 tests/archive.py
```

### Android build

Use Linux with Bash, zip, Python 3, JDK 17 or 21 including keytool, Android SDK platform 35 and Build Tools 35.0.0. Set ANDROID_HOME to the SDK directory. Alternatively set BUILD_TOOLS to the build tools directory and ANDROID_JAR to the platform jar. The workspace fallback uses sibling android-15 and android-35 folders.

```sh
bash test.sh
```

This runs the local tests, compiles Java and resources, packages the APK and verifies its signature. No Gradle or vendor APK is needed. The local test output is out/emulator-only.apk. Never distribute it. To build without running tests, use bash build.sh.

**Signing matters.** Fresh builds generate a new local test key. A different signing certificate cannot update the installed test app. Run `bash build.sh update` to produce the versioned update APK in `out/` and its checksum. A certificate mismatch stops the build. Use a protected copy of the 0.1.25 release PKCS12 with AURA_KEYSTORE and AURA_STORE_PASS in your local environment for compatible updates. Do not commit the key or password. Check the installed-build signer fingerprint against docs/continuity.md before distributing. The old test certificate is archived for reference.

## Architecture

- Main, Face, GlassPager and Swipe implement the interface. AudioPanel monitors Android call profiles.
- WatchLink owns the foreground connection, retries and notification delivery. TgSession serializes requests. Health and Metric parse and format readings. HealthLog stores successful snapshots.
- WatchSettings contains the user-confirmed controls. Relay handles opt-in Android notification forwarding. The historical AlertStore is excluded from the APK.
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

</div>
