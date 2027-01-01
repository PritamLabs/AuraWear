# Crown on Optimus 2 Pro

## Install without a file

Open **Settings → Face store → Crown**, choose a design and tap **Install animation**. Aura Wear checks the connected watch and builds Four dials on the phone. The two upper indicators show the hour digits. The two lower indicators show the minute digits. Read each indicator clockwise from zero at the top. At 10:08 the pointers show 1, 0, 0 and 8.

The watch selects a separate pointer drawing for each digit using its built-in clock. The background contains no recording of the time. Under **Playback → Playback speed**, choose Smooth for 16 frames or Fluid for 20. Original and Compact each use ten frames. Compact sends the smaller file. The phone can simulate these intervals using **Preview watch timing**. Aura selects suitable free space automatically. Review any proposed replacement before you confirm.

## Why Classic is a separate preview

**Preview classic hands** shows three hands turning around one centre on the phone. **Back to Four dials** restores the installable preview. On a clean installation there is no Classic install action. The app never substitutes a different face while sending.

The seven known A9504 layouts store fonts. They cannot describe a live hour, minute and second hand. The project has no verified 466 × 466 analog layout for this watch. A file for another panel or a video of moving hands cannot supply the missing clock behaviour.

## Layouts saved before 0.1.71

**Install saved hands** is available only with a layout previously confirmed for the connected watch. The app rechecks the private copy before building a face. **Forget saved layout** removes that copy and leaves the watch alone. This version has no file picker for Crown.

[CrownFace.java](../CrownFace.java) checks the WF 744 header, 466 × 466 panel, 262 × 262 preview, checksum, length, five separate resource records and compressed image rows. The final three resources must be separate elongated images centred at 233,233. The builder replaces the background and preview, preserves the source descriptors and overlays, then appends the animation. The firmware controls any movement. The original hand styles may differ from the preview.

## Verification

- [Regulator tests](../tests/RegulatorTest.java) check 1,440 time combinations for the four indicators. [Playback tests](../tests/FlowTest.java) check all four formats and simulated transfers.
- [Crown fixtures](../tests/CrownFaceTest.java) use synthetic stripes with artificial type values. They test resource preservation and rejection of invalid inputs. Never send a fixture to a watch.
- The Android 14 workflow checks the default preview, disconnected install message and the separate Classic preview.
- Physical checks remain open. For Four dials, verify the hour and minute pairs across a rollover and after waking the screen. For a previously saved layout, check the pivot and movement of each hand. Record the model, firmware and observations without personal identifiers.

[Return to Aura Wear](../README.md)
