# Security and privacy

## Report a problem privately

Use [private vulnerability reporting](https://github.com/PritamLabs/AuraWear/security/advisories/new) when available. Otherwise [request a private contact](https://github.com/PritamLabs/AuraWear/issues/new) with a short subject. Share the app version, affected component and reproduction steps with synthetic data through the private channel. Keep sensitive details out of public issues.

## What the app can access

- Aura Wear 0.1.74 omits the Internet permission and disables Android app backup. Saved health history is stored locally by watch. Privileged processes may still be able to read phone data.
- **Device notifications**, **Quick replies** and **Weather sync** start off. Android notification access allows the listener to see notifications. App alerts forward a selected app’s name with a generic message. Quick replies require confirmation on the phone. Weather uses a selected app’s notification for temperature. Revoke access in Android settings to disable the listener.
- Digital, photo layouts and Crown use the built-in generator. Install animation never opens a file picker. Photo and artwork import still use the Android document picker. A previously confirmed Classic copy stays private to the paired watch. **Forget saved layout** removes the local copy.
- The installed face list and small previews of artwork you send are stored locally for each paired watch. Previews may contain personal photos. Other apps can change the watch without updating these pictures. Check your watch before confirming removal. The saved list cannot start a transfer.
- Copied Bluetooth reports can include a watch name, address fragments and device status. Inspect reports before sharing. Never publish raw device logs, notification contents, personal measurements, private face files or signing credentials.

## Install a genuine release

Check the [release signer and file digest](docs/release.md). The signing certificate changed after 0.1.24. CI uses disposable keys for tests. If Android rejects an update, keep the installed app and its data while investigating.
