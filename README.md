# Aura Wear Check · 0.1.25.1
Experimental regression build. Install the APK from preview/check alongside Core. Data is kept separate under in.aurawear.check. Disconnect other companion apps while testing. Keep their installations intact. CI signs each run with a temporary key. This build excludes phone notification reading and message forwarding.

## Verification
- In Fitness, set 15 minutes. The first attempt is due in 15 seconds when connected and idle. Note the attempt count and received count. Manual reads leave the next automatic deadline intact. If all four reads fail, retry once after a minute. The connected service handles timing and Android may delay callbacks.
- Check two reads in a row. A failed or pending read shows a dash. History stores changed snapshots. A repeated identical record is not proof of a new measurement. Heart rate comes from saved records and the exact sensor time is unknown.
- Open Health trends and switch metric and period. Each date contributes its last saved record, missing dates have no value. Tap a column for details.
- Test disconnect, background recovery and reconnect on the watch. Report counts or errors only. Keep health values and addresses private.

Run bash tests/local.sh for the local suites and bash test.sh for the Android build with JDK 17, Android SDK 35 and Build Tools 35.0.0. The output is out/AuraWear-0.1.25.1.apk.
[License](LICENSE) · [Earlier Core notes](https://github.com/PritamLabs/AuraWear/tree/aaaa78feb2d3551b183eeafdf67cde0a014a0332)
