# Release checks

**Aura Wear 0.1.71** · Android 12+ · `in.aurawear.lab` · version code 76

Install [the signed APK](https://github.com/PritamLabs/AuraWear/releases/tag/v0.1.71) from the release assets. Download the companion checksum in the same directory to verify the exact file.

```sh
sha256sum -c AuraWear-0.1.71.apk.sha256
"$ANDROID_HOME/build-tools/35.0.0/apksigner" verify --verbose --print-certs AuraWear-0.1.71.apk
```

| Check | SHA-256 |
| --- | --- |
| APK file for 0.1.71 | `8d42bf9d6c4221b5e4de4b6966ffbba33d218c9980e77ec17e57979ca31cbf70` |
| Release signer since 0.1.25 | `0e0626183455f10bc34eddafbdbb48c922022d9fee25c52787535b56a9818a11` |

A matching certificate is required for an in-place update. The archived 0.1.24 test certificate is different. If an update fails, preserve app data, compare the installed certificate and check the version code. Uninstalling or clearing storage can erase local history.

## Maintainer checklist

1. Increment the manifest version and version code. Update the version labels, signing check, emulator upgrade baseline and release notes.
2. Run `bash test.sh`, `python3 tests/permissions.py` and `python3 tests/archive.py`. Inspect the **Verify** run on the exact source. It exercises a clean Android 14 emulator, test-key upgrade, gallery, transfer simulations and screenshots. Review the captures before publishing.
3. Configure `AURA_KEYSTORE` and `AURA_STORE_PASS` privately on a trusted build machine. Run `bash build.sh update`. The script checks for a single matching signer, package, version, alignment and ZIP integrity. Keep signing material and private backups out of Git and CI.
4. Verify the resulting APK and checksum in `out/`. Publish the signed file and its checksum as a pre-release against the reviewed source commit. Keep any publishing workflow separate from the release tag. Verify the tag, asset size and digest afterwards.
5. Before calling a build stable, test connection recovery, alert opt-in and revocation, repeated health reads, persistent history, first installation and a face change on the target hardware. Check [Classic hands](classic.md) separately. Record each unresolved device-specific limitation.

The historical APKs in `artifacts/` are retained for archive verification. Their [checksums](APK-SHA256SUMS) and [continuity notes](continuity.md) are separate from current release checks.
