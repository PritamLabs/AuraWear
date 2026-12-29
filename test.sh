set -e
bash build.sh
python3 tests/persistence.py
python3 tests/session.py
python3 tests/history.py
java -m jdk.compiler/com.sun.tools.javac.Main -cp out/classes -d out/tests tests/*.java
for i in Test TgTest AlertTest HealthTest AutoTest PowerTest SettingsTest SwipeTest MetricTest StressTest; do java -cp out/classes:out/tests in.aurawear.lab.$i; done
