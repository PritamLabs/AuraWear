# Release checklist

## Release series starting at 0.1.25

The new signing certificate SHA-256 is `0e0626183455f10bc34eddafbdbb48c922022d9fee25c52787535b56a9818a11`. The package remains in.aurawear.lab. Starting in 0.1.66, Device offers optional Android notification access. All three features start off. No access is required to connect or install faces. It cannot update the old test installation in place. Uninstalling erases private data. Keep release credentials outside the repository and CI. The test certificate below applies only to archived builds.

## 0.1.25 update

Run `bash build.sh update` with the new release key configured locally. Only a matching single signer can produce the update. Verify the standalone APK with `cd out && sha256sum -c AuraWear-0.1.31.apk.sha256`. Do not install a source ZIP, CI archive, or HTML download page. Respect Play Protect warnings and submit incorrect detections to Google for review.

## Existing 0.1.24 test builds

The package is `in.aurawear.lab`, version code 25. For an in-place update, keep the same signing identity and increment the version code. A fresh checkout generates a different local test key. If Android rejects an update, stop and compare certificates. Clearing storage or uninstalling can erase the only copy of local history.

Run these checks from the repository root with Android SDK Build Tools 35.0.0 installed.

```sh
python3 tests/archive.py
"$ANDROID_HOME/build-tools/35.0.0/apksigner" verify --verbose --print-certs artifacts/AuraWear-0.1.24.apk
```

Compare the signer SHA-256 with [the recorded fingerprint](continuity.md). For a compatible local build set AURA_KEYSTORE to the protected original PKCS12 path and supply AURA_STORE_PASS privately through the environment. Never print credentials or commit a keystore.

## Before a stable release

- Choose a dedicated production identity, keep an encrypted offline backup and test recovery. Plan a separate app ID or supported migration before changing the signer. Keep the test and production identities separate.
- Run the complete Android build and tests on a clean checkout. Verify the final signed package and publish its specific checksum alongside matching source. CI builds use temporary keys and must stay out of distribution.
- On a supported watch, compare saved readings with the watch, sync twice, reopen history and verify changed entries. Test empty history and a lost connection. Record firmware and pass/fail only.
- Check notification opt-in and revocation, reconnect, disconnection and update from a prior build with disposable data. Keep experimental features marked until hardware checks pass.
