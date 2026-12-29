# 0.1.25 Core

The Core APK excludes the phone notification listener, queue and forwarding controls. The earlier preview and historical releases below have different permissions.

# Security and privacy

Aura Wear 0.1.24 is an experimental build. Older archived APKs are retained for reference. Use the current source when investigating an issue.

## Reporting safely

Use [GitHub private reporting](https://github.com/PritamLabs/AuraWear/security/advisories/new) if available. If GitHub does not offer that option, [request a private contact](https://github.com/PritamLabs/AuraWear/issues/new) with a short subject only. Keep sensitive details out of public issues. Send the version, affected component, expected behavior and reproduction steps with synthetic data through the private channel.

## What stays on the phone

- The 0.1.24 manifest omits the internet permission and disables Android app backup. Local history uses SQLite indexed by watch address. Anyone with privileged access to the phone may still be able to read app data.
- Android notification access is optional and broad. The preview build forwards app names by default. Separately enabled previews send short message text for selected apps while unlocked. Never enable this on a shared watch. Revoke notification access in Android settings to stop the listener.
- A copied BLE report may include a watch name, address fragments and status details. Check clipboard contents before sharing anything. Never upload raw reports, notification text or personal measurements.

## Signing

The published APK uses a development certificate. Compare the fingerprint in [the compatibility notes](docs/continuity.md). A checksum can detect a changed file, but cannot establish who built it. Follow the [release checklist](docs/release.md) before distributing updates.
