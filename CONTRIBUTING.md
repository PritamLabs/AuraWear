# Contributing to Aura Wear

Start with [local setup](README.md#build-and-test). Keep a change focused on one behavior and describe what you observed before and after it. Include a regression test alongside a bug fix.

## Before opening a pull request

1. Run `bash tests/local.sh` and `python3 tests/archive.py`. Use `bash test.sh` for Android changes.
2. For changes to Bluetooth handling, test a timeout, an unrelated reply and disconnection. Use invented sample bytes and addresses. Keep model 564 and protocol 801 checks intact.
3. Preserve the metric IDs in [the compatibility notes](docs/continuity.md). For database changes, test upgrades with synthetic data from two watches and reopen the database.
4. State the Android version, watch firmware and whether the result came from a simulation, emulator or physical watch. Mark untested behavior explicitly.

Only submit work you can distribute under GPL-3.0-only. Keep vendor binaries, extracted assets, signing keys, health records, raw Bluetooth logs and personal screenshots out of commits. Follow [the security guide](SECURITY.md) for private reports.
