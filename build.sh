#!/bin/bash
set -eu
B=${BUILD_TOOLS:-../android-15}
J=${ANDROID_JAR:-../android-35/android.jar}
mkdir -p out/classes out/gen
"$B/aapt2" compile --dir res -o out/resources.zip
"$B/aapt2" link -I "$J" --manifest AndroidManifest.xml --java out/gen out/resources.zip -o out/raw.apk
java -m jdk.compiler/com.sun.tools.javac.Main -source 11 -target 11 -classpath "$J" -d out/classes *.java out/gen/in/aurawear/lab/R.java
"$B/d8" --min-api 31 --lib "$J" --output out out/classes/in/aurawear/lab/*.class
zip -qj out/raw.apk out/classes.dex
"$B/zipalign" -f 4 out/raw.apk out/aligned.apk
if [ ! -f out/test.p12 ]; then
 keytool -genkeypair -keystore out/test.p12 -alias test -keyalg RSA -keysize 3072 -validity 3650 -storepass android -dname "CN=Aura Wear Local Test"
fi
"$B/apksigner" sign --ks out/test.p12 --ks-pass pass:android --out out/AuraWear-0.1.19.apk out/aligned.apk
"$B/apksigner" verify --verbose out/AuraWear-0.1.19.apk
