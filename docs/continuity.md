# Handoff for the next maintainer

## Release series starting at 0.1.25

The new signing certificate SHA-256 is `0e0626183455f10bc34eddafbdbb48c922022d9fee25c52787535b56a9818a11`. The package remains in.aurawear.lab. Starting in 0.1.66, Device offers optional Android notification access. All three features start off. No access is required to connect or install faces. It cannot update the old test installation in place. Uninstalling erases private data. Keep release credentials outside the repository and CI. The test certificate below applies only to archived builds.

Target family FT_A9504 / FT_38153. Tested phone family Realme 9 Pro+, Android 14. The model and protocol gates are 564 and 801. Preserve them. Package in.aurawear.lab, min SDK 31, target 34, version code 79 for 0.1.74 (0.1.25 used 30 and 0.1.24 used 25). Increase version code before each update.

See [current release checks](release.md) and [Classic layout requirements](classic.md).

Archived 0.1.24 test certificate SHA-256
```
8ebd96e6075e051db3368db5d29e80cba25f3c54bb7fe1d927d9fd8a8850388e
```

## Watch face manager in 0.1.74

Use the current [face manager notes](0.1.74.md) for the user interface. In this version the Compact action can pick a verified vacancy itself. It preserves the saved per-face timing. A normal retry of a previously declined vacancy requires a tap. No automatic path may issue REMOVE.

- WatchLink schedules one read-only inventory after pairing when idle. A matching pair of lists can populate FaceIndex for that watch. Offline rows and cached previews never authorize a write. On reopening, a live result older than 30 seconds requires a new check.
- InstalledFaces distinguishes local thumbnails from missing artwork. The protocol can report the same identifiers and flags after another app changes a picture. Keep the local preview warning. Only eligible inactive photos and animations are manageable from this gallery.
- Standalone deletion uses a separate DialFlow with no upload payload. Confirm the exact live selection, recheck capacity and all rows, then verify disappearance and the remaining faces. Stop after a disconnect or uncertain result. Never retry deletion in the background.
- After an upload, wait for the watch to process the file. Only record a new local thumbnail after the device confirms the transfer and two matching inventories establish the expected target and type. Playback and the actual artwork still need a visual check.
- Run the manager cases in tests/upload.py. On hardware, start with a read-only refresh and a free space. Use only disposable artwork for replacement or removal tests.

## Motion in 0.1.73

Keep existing face IDs stable. Ten archived bookmarks and 106 visible designs share the 116-entry renderer. Smooth uses 16 frames at 100 ms, Fluid uses 20 at 80 ms and Original uses ten at 200 ms. Compact keeps ten samples at 200 ms and uses the 123-byte row stride from Smooth. Validate all four by frame count, length, stride, pointers, decoded pixels and transfer responses. Existing Original preferences apply until a speed is explicitly selected. Keep the clock mask out of background tiles. Watch timing is unverified. Crown defaults to Four dials on every clean installation. Classic can reuse a previously confirmed layout for the same watch. Never treat a font bank as a three-hand overlay.

## Watch face transfer in 0.1.73

On the extended protocol 801 path, OPEN uses type 1 for a standalone animation and 2 for a static custom WF. The inventory uses separate bits for removable (1), active (2), dynamic (4) and custom (8). A photo with both custom and dynamic bits might affect animation admission. OPEN code 6 alone does not establish why the watch refused the request.

A previous refusal is a hint scoped to the watch. Never use a saved ID to allow a write. The Compact review reads twice, checks the exact IDs and flags, and requires the user to choose a vacancy. Revalidate it before OPEN. This path never sends REMOVE. A normal new install can offer a separately confirmed replacement of one inactive removable photo with flag 13 when the only empty ID was previously refused. Keep cancellation, stale actions and reconnect tests in tests/upload.py.

## Milestones

- 0.1.25 integrates scheduled reads, automatic steps and stress, and trends under the original ID. For distribution use bash build.sh update with the new 0.1.25 signing identity. Emulator tests use disposable keys.

- 0.1.0–0.1.10 established discovery, BLE pairing, background connection and audio diagnostics.
- 0.1.11 added model-specific status, watch pairing, separate calling address and Find Phone.
- 0.1.12–0.1.17 added locator, alerts, connection recovery, Bluetooth prompt and saved health reads.
- 0.1.18 added watch settings, sleep and the alternative SpO₂ read.
- 0.1.19–0.1.23 added the violet theme, per-watch SQLite history, swipe navigation and compact watch controls.
- 0.1.24 appends stress as metric 4. Keep 0 activity, 1 heart rate, 2 SpO₂ and 3 sleep stable. No destructive schema changes.

The snapshot history was reconstructed from available project directories, not an original upstream log. Baseline 0.1.11 and 0.1.13–0.1.24 were available. No separate source for 0.1.0–0.1.10 or 0.1.12 was found. 0.1.19 resources were missing from its source folder and are supplied from 0.1.20 as a reconstruction. Old snapshots may be incomplete. Only the latest source is the supported rebuild target. APK hashes cover the available original local builds.

## Stress verification

The read-only request uses group 4, selector 0x10 and the existing sequenced, CRC-checked transport. Retry history once after a timeout. Stress is distinct from SpO₂. The parser takes a dated record with six-byte samples and uses the latest usable score. The current 1–100 filter and response header assumptions need hardware confirmation. Do not treat a record timestamp as the phone sync time. Only the latest usable score per sync is saved. Test unknown, empty, interrupted and stale replies before expanding support.

## Recovery

Clone main, read README.md and run bash test.sh. Historical APKs are in the repository under artifacts. The separate recovery bundle is outside this repository. Private signing material, the vendor application, local health history and user screenshots are excluded.
