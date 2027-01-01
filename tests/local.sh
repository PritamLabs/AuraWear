#!/usr/bin/env bash
# Run the pure Java fixtures and Python simulations without the Android SDK.
set -euo pipefail
cd "$(dirname "$0")/.."
tmp=$(mktemp -d)
trap 'rm -rf "$tmp"' EXIT
python3 tests/persistence.py
python3 tests/session.py
python3 tests/upload.py
python3 tests/history.py
java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -d "$tmp" \
  MotionTheme.java CropTransform.java WatchCode.java FitnessMonth.java DialFile.java A9504.java CrownFace.java OfflineFace.java Regulator.java DialFlow.java ButtonProbe.java Walk.java WatchClock.java SnapshotCsv.java WatchProfiles.java Changes.java ReadingCard.java Trends.java Automation.java DayGoals.java AlertRules.java ReminderPlan.java AlertQueue.java Alerts.java AudioState.java AutoTarget.java BluetoothPrompt.java \
  BondCheck.java Candidates.java Fastrack.java Finder.java Health.java LinkStats.java \
  Metric.java Report.java Retry.java Swipe.java TgFrames.java Trial.java WatchSettings.java tests/*.java
for test in tests/*Test.java; do
  name=$(basename "$test" .java)
  java -ea -cp "$tmp" "in.aurawear.lab.$name"
done
