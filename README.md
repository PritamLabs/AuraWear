# Aura Wear Track · 0.1.25.2
Experimental regression build. Install the APK from preview/track alongside Core. Data is kept separate under in.aurawear.track. Disconnect other companion apps while testing. Keep their installations intact. CI signs each run with a temporary key. This build excludes phone notification reading and message forwarding.

## Verification
- In Fitness, enable Auto steps & stress once for the connected watch. This works independently of full sync. Reopening the app or entering Fitness requests both with short cooldowns. Expected foreground cadence is 20 seconds for steps and 60 seconds for saved stress. Background targets are 2 and 5 minutes. Busy sessions and Android scheduling can delay checks. No phone steps are written to the watch. Test with actual movement and a completed watch measurement. The watch may provide older stored records. An empty stress result triggers one history lookup. Hardware validation pending.
- In Fitness, set 15 minutes. The first attempt is due in 15 seconds when connected and idle. Note the attempt count and received count. Manual reads leave the next automatic deadline intact. If all four reads fail, retry once after a minute. The connected service handles timing and Android may delay callbacks.
- Check two reads in a row. A failed or pending read shows a dash. History stores changed snapshots. A repeated identical record is not proof of a new measurement. Heart rate comes from saved records and the exact sensor time is unknown.
- Open Health trends and switch metric and period. Each date contributes its last saved record, missing dates have no value. Tap a column for details.
- Test disconnect, background recovery and reconnect on the watch. Report counts or errors only. Keep health values and addresses private.

Run bash tests/local.sh for the local suites and bash test.sh for the Android build with JDK 17, Android SDK 35 and Build Tools 35.0.0. The output is out/AuraWear-0.1.25.2.apk.
[License](LICENSE) · [Earlier Core notes](https://github.com/PritamLabs/AuraWear/tree/aaaa78feb2d3551b183eeafdf67cde0a014a0332)
