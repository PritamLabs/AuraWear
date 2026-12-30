#!/bin/bash
set -euo pipefail
cd "$(dirname "$0")"
B=${BUILD_TOOLS:-../android-15}
J=${ANDROID_JAR:-../android-35/android.jar}
if [ -n "${ANDROID_HOME:-}" ]; then
 B=${BUILD_TOOLS:-$ANDROID_HOME/build-tools/35.0.0}
 J=${ANDROID_JAR:-$ANDROID_HOME/platforms/android-35/android.jar}
fi
mkdir -p out/classes out/gen
find out/classes out/gen -type f \( -name '*.class' -o -name 'R.java' \) -delete
"$B/aapt2" compile --dir res -o out/resources.zip
"$B/aapt2" link -I "$J" --manifest AndroidManifest.xml -A assets --java out/gen out/resources.zip -o out/raw.apk
qr=out/zxing-3.5.3.jar
if [ ! -f "$qr" ]; then
 curl -fsSL --retry 3 https://repo.maven.apache.org/maven2/com/google/zxing/core/3.5.3/core-3.5.3.jar -o "$qr.tmp"
 mv "$qr.tmp" "$qr"
fi
echo "8d8064c1636fdaef7189dd9055c7d59950a8940a12f2293956446ec3c109fd82  $qr" | sha256sum -c -
sources=()
for src in *.java; do
 case "$src" in Relay.java|AlertQueue.java|AlertStore.java) continue;; esac
 sources+=("$src")
done
java -m jdk.compiler/com.sun.tools.javac.Main -source 11 -target 11 -classpath "$J:$qr" -d out/classes "${sources[@]}" out/gen/in/aurawear/lab/R.java
"$B/d8" --min-api 31 --lib "$J" --output out out/classes/in/aurawear/lab/*.class "$qr"
zip -qj out/raw.apk out/classes.dex
"$B/zipalign" -f 4 out/raw.apk out/aligned.apk
# Disposable builds never become update artifacts.
update=out/AuraWear-0.1.48.apk
if [ "${1:-test}" = update ]; then rm -f "$update" "$update.sha256" "$update.idsig"; fi
case "${1:-test}" in
 test)
  if [ ! -f out/test.p12 ]; then
   keytool -genkeypair -keystore out/test.p12 -alias test -keyalg RSA -keysize 3072 -validity 3650 -storepass android -dname "CN=Aura Wear Local Test"
  fi
  AURA_KEYSTORE=out/test.p12
  export AURA_STORE_PASS=android
  ;;
 update)
  : "${AURA_KEYSTORE:?Release keystore required}"
  : "${AURA_STORE_PASS:?Supply password privately}"
  export AURA_STORE_PASS
  ;;
 *) echo "Use bash build.sh test or bash build.sh update" >&2; exit 2;;
esac
tmp=$(mktemp -d out/sign.XXXXXX)
trap 'rm -rf "$tmp"' EXIT
apk="$tmp/candidate.apk"
"$B/apksigner" sign --ks "$AURA_KEYSTORE" --ks-pass env:AURA_STORE_PASS --out "$apk" out/aligned.apk
"$B/apksigner" verify --verbose --print-certs "$apk" > "$tmp/cert"
"$B/zipalign" -c 4 "$apk"
unzip -tq "$apk"
"$B/aapt2" dump badging "$apk" > "$tmp/package"
grep -F "package: name='in.aurawear.lab' versionCode='53' versionName='0.1.48'" "$tmp/package"
if [ "${1:-test}" = update ]; then
 expected=0e0626183455f10bc34eddafbdbb48c922022d9fee25c52787535b56a9818a11
 if ! grep -Fxq "Signer #1 certificate SHA-256 digest: $expected" "$tmp/cert" || ! grep -Fxq 'Number of signers: 1' "$tmp/cert"; then
  echo "Signer mismatch with the 0.1.25 release identity. No update created." >&2
  exit 1
 fi
 mv "$apk" "$update"
 (cd out && sha256sum AuraWear-0.1.48.apk > AuraWear-0.1.48.apk.sha256)
else
 mv "$apk" out/emulator-only.apk
 echo "Local test only. Do not distribute or install over the original."
fi
