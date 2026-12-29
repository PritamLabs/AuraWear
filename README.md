# Aura Wear 0.1.20 • Experimental Android build

Use only with your own Fastrack Optimus 2 Pro. This project does not redistribute the Fastrack APK. No original companion app is required to run the test. Firmware 6.2.17 has not been tested with this build.

1. Select Go to BLE scan, scan and connect your own watch. Complete Android pairing only if required.
2. Use Read watch battery & status. Aura enables notifications and queries watch info and battery. This uses vendor-specific BLE requests, not just Android signal readings. No firmware update, reset, system time change or unbind command is included.
3. If the watch reports itself unpaired, Pair Aura with watch offers an optional, persistent companion pairing request. Only proceed if that is what you want. A rejection, timeout or additional verification can stop setup. Do not reset the watch to force a result.
4. Watch pairing Yes means the watch reported a paired flag. This does not establish account ownership or full synchronization. Test Find Phone from the watch with alarm volume set comfortably. The alert lasts up to eight seconds and can be stopped in the app. A bonded watch starts status reads automatically. At zero alarm volume Aura requests vibration.
5. Set up calling appears only with a usable watch-reported audio address. Compare the ending and only approve your own device. An existing bond opens Android Bluetooth settings. A separate unpaired address offers Android pairing. Check the Phone calls row for the actual connection state. This build does not force audio routing.
6. Copy BLE report to share status manually. It includes the watch name and partial address. Do not share it publicly.

## What was checked
Static interoperability analysis used the supplied Fastrack Smart APK 6.51.0.3491260. The device-info, battery and calling-address request builders were traced through jp.m, jp.k and jp.l, respectively. The pairing flow is based on the non-legacy jp.f branch. Binding is not attempted automatically. An additional vendor verification response stops the flow. Find Phone handling uses the event dispatch to the TouchGUI listener. No replay of credentials, firmware image or arbitrary BLE command entry is included. Full settings readback, live sensor measurement, watch faces and unrestricted key remapping are outside this build.

The background service stays active on minimize and tries three times before confirmed pairing and retries at up to 60-second intervals after confirmation while the service runs. Profile tests and full Find Phone functionality still require hardware confirmation. The older Learn Find Phone fallback compares exact message patterns in memory and can misidentify events. Use the native listener first.

## Build and tests
Android 12+, JDK 21, build tools 35.0.0, Android platform 35, zip, Python 3. Set BUILD_TOOLS and ANDROID_JAR to absolute locations. Run bash build.sh. The script generates a local test key. It is not the signing key of the distributed test APK. Do not publish it.
Run python3 tests/session.py for simulated GATT tests. After building, run the following for the remaining JVM tests.

    java -m jdk.compiler/com.sun.tools.javac.Main -cp out/classes -d out/tests tests/*.java
    java -cp out/classes:out/tests in.aurawear.lab.Test
    java -cp out/classes:out/tests in.aurawear.lab.TgTest

## Alert test
For model 564 and protocol 801, test the generic alert without granting notification access. The new encoder uses the notification layout observed in z9i, l2a and hcm. Watch rendering and reply codes require device testing. After a successful display test, optional Android notification access and All apps or individual selection allow generic app alerts only. All apps includes future apps in the same user profile. Ongoing, non-clearable, foreground service, group summary and Aura notifications are excluded. If Android hides an app label, Aura uses its package name. No notification text is read or stored. Selections are saved per BLE address. Disconnect clears pending alerts. Same-address pairing restores choices. A different watch starts with forwarding off. Updates within 10 seconds per app and duplicates are skipped. Up to 12 different app alerts wait for up to 30 seconds while busy. Disconnect in the service notification to stop automatic BLE retries. Reboot and force-stop require starting Aura manually. The audio profile remains Android-managed.

Run java -cp out/classes:out/tests in.aurawear.lab.AlertTest for retry and notification framing tests.

## 0.1.18
Auto-connect on open uses the last verified BLE address, falling back to a saved per-watch alert key or an unambiguous compatible Android bond. If no safe match exists, select the BLE watch once. Manual disconnect cancels retries. Reopening Aura with the toggle on starts another session. Android controls calling separately. Automatic setup never requests pairing. Run AutoTest along with the other JVM tests.
Version 0.1.18 requests Android Bluetooth enable on foreground entry after Nearby devices access. Cancel suppresses automatic prompts for that visit. Test with PowerTest.

In Fitness, Sync health reads daily totals, heart rate and SpO₂. Read saved SpO₂ checks the watch independently. After a timeout it requests history once. Read sleep duration uses the current sleep header. These are experimental stored records. No sensor is started by reading. A historical value can be older than today. Check the date against the watch.

Settings sends individual changes only after a confirmation. Schedules are suggested inputs. A reply does not establish the setting was applied. Verify on the device. Hourly monitoring can increase power use. No physical watch or Android UI test was available.

## 0.1.20
Fitness saves every successful activity, heart rate, SpO₂ and sleep sync result per BLE watch address in app-private SQLite. Identical syncs stay separate. History displays phone save time and the watch record date. It does not collect unsynced tests directly from the sensors. Failed requests do not replace successful results. Clear data or uninstall removes this local history. See tests/history.py and tests/session.py.
