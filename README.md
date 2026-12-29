# Aura Wear · 0.1.24

Android companion for Fastrack Optimus 2 Pro, built for PritamLabs. The project is independent of the watch manufacturer. This is a private development backup.

## Start here

- Install the signed update over Aura Wear 0.1.23 to retain locally saved history. The application ID is `in.aurawear.lab`. Do not uninstall or clear storage to solve an update error.
- On first use, open Lab and select your own watch. Android Bluetooth calling is separate from the BLE data link.
- In Fitness, choose **Sync health** for activity, heart rate, SpO₂ and stress. Use **Read sleep duration** separately. **Read saved stress** reads the most recent usable entry from a watch response. It does not start a sensor.
- A sync records a snapshot even when the value repeats. History is private to the installation, indexed by watch address. The watch record date and phone save time have different meanings. App data and personal measurements are not in this repository.

## Rebuild and test

Use Linux with Bash, zip, Python 3, JDK 17 including keytool, Android SDK platform 35 and Build Tools 35.0.0. Set ANDROID_HOME to the SDK directory. Alternatively set BUILD_TOOLS to the build tools directory and ANDROID_JAR to the platform jar. The workspace fallback uses sibling android-15 and android-35 folders.

```sh
bash test.sh
```

This compiles Java and resources directly, packages and signs the APK, verifies its signature and runs the local tests. No Gradle or vendor APK is needed. The output is out/AuraWear-0.1.24.apk. To build without running tests, use bash build.sh.

**Signing matters.** Fresh builds generate a new local test key. A different signing certificate cannot update the installed test app. Use a protected copy of the original PKCS12 with AURA_KEYSTORE and AURA_STORE_PASS in your local environment for compatible updates. Do not commit the key or password. Check the installed-build signer fingerprint against docs/continuity.md before distributing. This test identity is unsuitable for a public production release.

## Project map

- Main, Face, GlassPager and Swipe implement the interface. AudioPanel monitors Android call profiles.
- WatchLink owns the foreground connection, retries and notification delivery. TgSession serializes requests. Health and Metric parse and format readings. HealthLog stores successful snapshots.
- WatchSettings contains the user-confirmed controls. Relay and AlertStore implement opt-in app-name forwarding.
- tests contains Java fixtures, simulated GATT tests and a SQLite reopen test. See [continuity notes](docs/continuity.md) and [historical notes](docs/earlier-notes.md).

## Known limits

Status, stored SpO₂, heart rate, activity and calling worked in earlier device tests. Stress in 0.1.24 is experimental. Check a fresh result on the watch, sync twice and confirm both history entries after reopening. If the watch has no saved stress value, the app does not fabricate a score. This app does not perform firmware updates, resets, or full watch backups.
