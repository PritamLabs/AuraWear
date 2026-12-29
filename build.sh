#!/bin/bash
set -eu
B=${BUILD_TOOLS:-../android-15}
J=${ANDROID_JAR:-../android-35/android.jar}
if [ -n "${ANDROID_HOME:-}" ]; then
 B=${BUILD_TOOLS:-$ANDROID_HOME/build-tools/35.0.0}
 J=${ANDROID_JAR:-$ANDROID_HOME/platforms/android-35/android.jar}
fi
mkdir -p out/classes out/gen
find out/classes out/gen -type f \( -name '*.class' -o -name 'R.java' \) -delete
"$B/aapt2" compile --dir res -o out/resources.zip
"$B/aapt2" link --rename-manifest-package in.aurawear.track -I "$J" --manifest AndroidManifest.xml --java out/gen out/resources.zip -o out/raw.apk
# Core never compiles the phone notification listener or forwarding queue.
sources=()
for src in *.java; do
 case "$src" in Relay.java|AlertQueue.java|AlertStore.java) continue;; esac
 sources+=("$src")
done
java -m jdk.compiler/com.sun.tools.javac.Main -source 11 -target 11 -classpath "$J" -d out/classes "${sources[@]}" out/gen/in/aurawear/lab/R.java
"$B/d8" --min-api 31 --lib "$J" --output out out/classes/in/aurawear/lab/*.class
zip -qj out/raw.apk out/classes.dex
"$B/zipalign" -f 4 out/raw.apk out/aligned.apk
if [ -n "${AURA_KEYSTORE:-}" ]; then
 : "${AURA_STORE_PASS:?Set password for external signing key}"
elif [ ! -f out/test.p12 ]; then
 keytool -genkeypair -keystore out/test.p12 -alias test -keyalg RSA -keysize 3072 -validity 3650 -storepass android -dname "CN=Aura Wear Local Test"
fi
if [ -z "${AURA_KEYSTORE:-}" ]; then
 AURA_KEYSTORE=out/test.p12
 export AURA_STORE_PASS=android
fi
"$B/apksigner" sign --ks "$AURA_KEYSTORE" --ks-pass env:AURA_STORE_PASS --out out/AuraWear-0.1.25.2.apk out/aligned.apk
"$B/apksigner" verify --verbose out/AuraWear-0.1.25.2.apk
