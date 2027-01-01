# Classic hands on Optimus 2 Pro

**Current status · Experimental.** The phone preview has live hour, minute and second hands. There is no verified Optimus 2 Pro analog template in this project. All seven known A9504 custom layouts use fonts. A file from a different panel or a video of moving hands cannot supply a live clock.

## What happens when you tap Install animation

1. Open **Settings → Face store → Crown** and choose a face. **Install animation** opens the local check on first use. Cancelling returns to the preview.
2. Choose a trusted, unmodified .watch, .bin or ZIP from a face you already saw running on your own Optimus 2 Pro. You can check the file offline. To save a matching layout, connect the same paired watch.
3. Confirm only if the original face actually kept time with three hands turning around a single centre. A file passing the checks below is insufficient evidence by itself. If any hand was decorative or stationary, cancel.
4. Aura Wear saves one private layout for this watch. On later installs it rechecks that copy. **Forget saved layout** removes the local copy and leaves the installed watch face alone.
5. The app renders the animated background, index marks and numbers, preserves the source overlays and then checks the watch connection and slot list. Read the ID and confirmation carefully. Prefer an empty slot. Replacing an existing face first removes it.

Without the original layout, the Classic preview is still available. **Preview Four dials** is a separate option. Its upper two pointers encode hour digits and its lower pair encode minute digits, clockwise from zero at the top. Tap **Back to classic hands** to return.

## Compatibility boundary

[CrownFace.java](../CrownFace.java) supports a limited subset aimed at preserving complete resources. It checks a still WF 744 header, 466 × 466 panel, 262 × 262 preview, checksum, length, five separate resource records and row-compressed PA data. The last three layers must be separate, elongated images centred at 233,233. A ZIP may contain only one matching candidate. Fonts, shared resources, tiled sprites, extra complications and unsupported image layouts are rejected. A genuine file outside this subset may fail the check.

The builder replaces the first two images, leaves original descriptor bytes and overlay images unchanged, then appends ten background frames. It does not assign rotation instructions or draw a time into the loop. The original watch firmware and the original overlay records control any movement. The hand styles may differ from the preview.

## Validation

- [The Java fixture](../tests/CrownFaceTest.java) uses synthetic stripes with artificial type values. It checks preservation, malformed inputs, ambiguous archives and separation from the regular digital transfer path. Never send a fixture to a watch.
- Android 14 tests exercise the setup dialog and the explicit Four dials choice. Local renderer tests exercised the 50 Crown backgrounds using synthetic layers.
- **Physical testing remains open.** Confirm the original layout first. For a real transfer check the selected ID, alignment, second-hand movement, a minute rollover and the hour hand’s progression. Wake the screen again and compare with the watch’s clock. Record firmware, model and the observed result without identifiers or personal data.

[Return to Aura Wear](../README.md)
