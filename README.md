# Aura Wear Core · 0.1.25

Core test build in preview/core. The earlier preview at the parent path includes notification access and is not the Core build. Smart Automation test branch for the Fastrack Optimus 2 Pro, Android 12+. This is an independent PritamLabs project. [Original 0.1.24](https://github.com/PritamLabs/AuraWear/releases/tag/v0.1.24) · [GPL-3.0-only](LICENSE)

**Separate installation** · The preview uses `in.aurawear.preview` and its own storage and development key. Keep the original app installed. Disconnect its BLE service and turn off Auto-connect before testing this build. Avoid two active companions. Do not unpair or reset the watch. Settings, permissions and local history are separate. Each CI build uses a fresh test key, so keep any important history in the original installation.

## Test path

1. Connect your own Optimus 2 Pro in Lab. Verify the watch before approving any pairing. Existing model and protocol checks remain required.
2. Under Fitness → Smart automation, enable a 15, 30 or 60 minute interval. This uses the connected foreground service and reads saved results, not live measurements. The first cycle starts after setup while idle. Optional sleep checks run every six hours. Android may defer background work. Disconnect ends scheduled work. Battery refresh targets five minutes and defers during transfers.
3. Open Fitness → Health trends. Each watch date contributes its last saved result. Weekly and monthly bars show the mean of available daily results. Missing days remain gaps. Stored scores can be stale. One user reported matching saved stress on 0.1.24. Validate again on this build.
4. Alerts only sends a fixed test message. This build excludes the Android notification listener, app forwarding and message previews. Android may still ask to display its own connection notification.
5. Settings → Wallpaper colours changes the accent and panel palette. Violet remains the default.

## Boundaries

Hardware tests on this version are pending. No new time, weather, watch face or hardware button commands are sent. [Security](SECURITY.md) · [Contribution guide](CONTRIBUTING.md)

## Build and test

Use Linux, JDK 17, zip, Python 3 and ANDROID_HOME with Android 35 and build tools 35.0.0. Run `bash tests/local.sh` without the SDK or `bash test.sh` for a complete preview build. Use a disposable key. Never use a production key in CI. Output is out/AuraWear-0.1.25.apk. Files under artifacts refer to the older test builds.
