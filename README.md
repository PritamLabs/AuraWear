# Aura Wear

[![Verify](https://github.com/PritamLabs/AuraWear/actions/workflows/verify.yml/badge.svg)](https://github.com/PritamLabs/AuraWear/actions/workflows/verify.yml) · [GPL-3.0-only](LICENSE) · Android 12+ · Pre-release source 0.1.67

Aura Wear connects a **Fastrack Optimus 2 Pro** to an Android phone over Bluetooth Low Energy. Read saved activity and health data, browse each watch’s history offline and manage optional alerts. PritamLabs develops Aura Wear independently of the manufacturer.

**[Archived 0.1.24 test APK](https://github.com/PritamLabs/AuraWear/releases/download/v0.1.24/AuraWear-0.1.24.apk)** · [Checksums](docs/APK-SHA256SUMS) · [Verify the signature](docs/release.md) · [Report a bug](https://github.com/PritamLabs/AuraWear/issues/new/choose)

> The archived 0.1.24 build uses a separate test certificate. Saved stress readings still need confirmation on a physical watch. Use it for testing and keep any important records separately.

## Aura Wear 0.1.67 • Night Eyes

For Android 12+ and Fastrack Optimus 2 Pro. This is a pre-release. Use the signed APK on [GitHub Releases](https://github.com/PritamLabs/AuraWear/releases/tag/v0.1.67). Existing 0.1.66 users can update in place.

- Open **Faces → Digital** for Night Eyes, Ember Eyes and Fire Tide. The two eye designs glance sideways and blink. Fire Tide rises and recedes. The new designs are first in the gallery. Saved face IDs are unchanged.
- Time floats over the artwork. We removed the clock panels, date and gallery badges. Existing custom engravings remain editable. The encoder renders at twice the panel resolution, then allocates more of the fixed 466 × 466 data budget to detailed rows.
- **Crown → Preview Four dials** shows a new experimental watch layout. Read the top pair as hours and the bottom pair as minutes. Each hand represents one decimal digit, starting at 0 straight up and moving clockwise to 9. The watch selects the indicators from the stacked clock. Classic hands around a single centre are still a phone preview. The A9504 custom pack lacks a verified classic hands template.
- **Connect** groups pairing and Bluetooth tools. Button tests are under **Button diagnostics**. The separate animation demo is retired. Aura violet remains the app accent.

The original A9504 pack is still required for a first install. The ten-frame format, file sizes and slot checks are unchanged. Check the face and selected slot before confirming. A replacement removes the old face first. An interrupted transfer can leave the slot empty. The new rendering and Four dials still need physical watch testing.

## 0.1.66 • Aura Violet and Device

The interface uses Aura violet (#D2BAFF) on Home, Device, the navigation bar, the watch-face library, editor and installer. Individual dial designs keep their own colour palettes. No change to the animation format or ID checks from 0.1.65.

- Swipe the Home summary between Steps and Sleep. Edit each goal on its card. **Vitality Index** shows the average percentage of recorded goals reached today, capped at 100% per goal. Steps, active time and sleep count only when a target and a record are available. Tap to see the breakdown and change targets. This local score is independent of any manufacturer score.
- **Train** times workouts on the phone. **Edit multisport** controls those shortcuts. The watch walk tracker is separate. **Bytes** compares the day's readings with goals. **Faces** opens the original gallery.
- **Device** includes connection status, battery, watch previews and alert settings. **My alarms** and **Event reminders** schedule daily and one-time wrist alerts for the paired watch. They require the phone service and an active connection. They may be late or missed and do not write the watch's native alarm list. Use the phone Clock for essential alarms.

### Optional Android notification access

Off by default per watch. Android asks for notification access separately. The app has no Internet, location, SMS or contacts permission. The bridge operates on the current user profile and does not store notification text. Use Android notification access settings to revoke access.

- **Device notifications** forwards the app name and a generic alert for chosen apps or all apps. Ongoing, grouped summary, foreground service and Aura alerts are skipped. Pending alerts expire after 30 seconds and clear on disconnect.
- **Quick replies** stores editable phrases locally. Select an active message with a compatible Android reply action on the unlocked phone and confirm the recipient and text before sending. No automatic replies or watch-side input.
- **Weather sync** finds temperature notifications on demand. Select a source to send temperature changes to your watch as alerts. The native forecast widget is separate. Temperature alerts require a phone notification showing °C or °F.

Use the Android emulator for UI and upgrade checks. Test delivery on the paired watch before relying on it. The gallery still needs a compatible native template for live analog hands.

## 0.1.65 • Replace an animation in its own slot

An Optimus 2 Pro played a ten-frame animation in ID 3. A later attempt to install another animation in ID 2 returned OPEN code 6 after removing that face. The watch declined the request before receiving any animation data. The reason for code 6 is unconfirmed.

1. **Faces → Custom → Check watch faces** checks the list twice without changing it. Look for the animation ID and any empty IDs. **Copy face list** includes the reported flags.
2. **Faces → Digital → Install animation** locks a single existing animation even when inactive or when a different slot is empty. With several animations, select the intended one on the watch before starting. With no animation, Aura offers an empty ID first. Only a full watch without animations can offer the initial ordinary face for replacement.
3. If the target is active, switch to a different face **on the watch**. **Check watch now** only reads the list. If the ID or permissions change unexpectedly, the transfer stops. Cancel to keep the old face.
4. **Replace animation** shows the ID and asks for explicit confirmation. **Delete & install permanently removes the old face before upload.** There is no backup. The watch can refuse even a verified empty slot. Keep the old face if losing it would be a problem.
5. After a refusal, check the list. Do not delete another face. If a replacement in this version left an empty ID, a later manual install prefers that ID when it is still empty and no animation is listed. No automatic retry or photo fallback is sent.

The tests simulate active and inactive animation IDs, full and partially filled lists, changed permissions, rejected uploads, and recovery with two empty slots. Check playback and replacement on the physical watch. Playback timing and the phone-only analog preview are unchanged.

## 0.1.64 • Animation installation on a full watch

The Optimus 2 Pro returned OPEN code 3 before any artwork was sent to an occupied ID. Version 0.1.64 sends animation data only to a slot verified empty. A free slot is the safest choice.

1. Select a face you are willing to lose on the watch. In **Home → Faces → Digital**, choose a design and tap **Install animation**.
2. On a full watch, Aura remembers the current replaceable ID. When prompted, switch to another face on your wrist. Keep the phone screen open. You can cancel without removing anything.
3. Check the old ID and tap **Replace**. **Delete & install** permanently removes that inactive face. A failed installation can leave the slot empty. There is no automatic backup. Use **Keep face** if you cannot afford to lose it.
4. Aura checks the ID and permissions again, waits three seconds after a successful removal reply and checks the remaining list. Only an unchanged list with exactly the selected ID missing allows upload. A stale listing can trigger two more read-only checks. There is no second removal or still-image retry.
5. Check playback on your watch. If needed, **Copy transfer report** includes the slot list and transfer replies. If a removal succeeded but upload failed, use the empty slot instead of deleting another face.

Live analog hands still require a compatible A9504 template. Crown is a phone preview. Tests use a simulated watch and Android 14 emulator. Physical playback and slot release need verification.

## 0.1.63 • Selected face updates

1. Select the face you want to replace on the watch. Open **Home → Faces → Digital**, choose a design and tap **Install animation**. A pending sync will finish first. Keep Bluetooth on and the watch charged.
2. Review the ID shown by the watch. **Replace current** requests an animation directly in that ID after confirmation and a second ID check. This is available only for ordinary or dynamic faces flagged as replaceable. Aura never removes the active face.
3. If the watch declines an update, choose **Switch first** on the next attempt, then select a different face on your wrist. Aura checks your original ID and waits for confirmation. A protected slot stays protected. Reusing an inactive custom photo requires explicit deletion and can leave that slot empty on failure.
4. A successful transfer does not prove motion playback. If the new ID is listed as inactive, select it on the watch. Under **Settings → Watch face studio → Watch & template settings → Last install report** you can copy the watch's ID flags, byte counts and reply codes. The animation path never sends a still image.

The gallery uses independent wordmarks, multiple numeral families and animated scenes. The encoder retains the WF field sizes and ten-frame motion table. The physical watch supplies the live time. **Crown** is a phone preview until an FT_A9504 layout with native analog hands is available. Neither a still snapshot nor a digital clock is substituted for hands.

Home shows watch status, the step goal, activity tiles and shortcuts. Tap the watch name for device options. Sync controls follow the current connection. Health data remains local.

Run `bash tests/local.sh` for the offline suite. You may pass your own verified pack to `python3 tests/upload.py /path/to/custom_FT_A9504.zip`. Android CI exercises the upgrades and UI on an emulator, renders the face catalogue and independently decodes compressed animation frames. No firmware is changed.

## 0.1.62 • Animated gallery and Home

Open **Home → Faces → Explore → Digital** and tap a design. Use **Clock & markers** to adjust its position, colour and ticks. **Install animation** builds ten distinct frames, checks the moving package and waits for a busy sync to finish. It never retries as a photo. Use **Custom** for photos. The watch draws live digits. Animations and custom digits require a wrist check.

**Replace current** remembers the selected ID. If asked, change to another face on the watch while the app checks the slot again. Confirm the same ID before sending. Active and locked slots cannot be overwritten. Only use a separate removal option if you accept losing the old face even if transfer fails. The app checks the inventory again before writing. Check the watch display for playback.

The supplied Optimus layout format has seven digital positions. Crown previews real-time hands on the phone and disables installation until a compatible native hands format is available. It never converts the preview to digital. Home shows the saved watch metrics with device controls, a goal and editable tiles.

## 0.1.61 • Photo Watchface

Open **Home → Faces → Custom**. Choose a camera shot, a single picture from the Android picker or a studio background. Drag, pinch, rotate or reset the round frame. The next screen lets you edit the frame again, select the clock colour and choose one of seven display positions. The phone draws a preview. The watch draws its live time and date. White is the original colour. Other tints are experimental.

Select **Next**. A previously imported, verified Optimus template is reused. If needed, select your original `custom_FT_A9504.zip` once. The watch must be paired, connected and at least 30% charged. In **Replacing with**, the numbers are watch IDs. Only the next available ID or a permitted replacement is selectable for installation. Switch off the current photo on the watch, then refresh slots. A thumbnail marked local is the last image sent by this editor for that photo ID, stored privately per watch. The device supplies IDs and flags, so other slots use placeholders.

**Install on Device** asks for confirmation. Replacing an existing face removes it before sending the new image. A failed upload can leave that slot empty. **Delete** is independent, requires confirmation and ends after checking the remaining IDs. Active, built-in and protected faces are locked. A changed inventory cancels the operation. Verify the result on the watch. Automated tests use simulated watch responses.

**Explore** retains Crown and Digital. **My Watch faces** shows saved and recent designs. The original Watch face studio is still available.

## 0.1.60 • Repeat animation installs and Home controls

Open **Faces → Digital → Voyager → Install animation → Send animation**. The watch pack must contain a ten-frame video. Missing or invalid video data stops the transfer. Choose a free ID first to keep the existing face. If the watch is full, choose **Reuse ID**, switch to a built-in face on the watch and check the selected ID again. Only an inactive, writable animation can be updated. When the new design is listed but inactive, select it on the watch. Reinstall is a separate destructive choice that requires confirmation. An accepted transfer cannot prove playback. **Last install report** retains the animation result separately from later photos.

Crown opens with live analog hands. The reviewed FT_A9504 pack has seven digital templates. Exporting an analog MP4 saves a phone preview. Sending the background with digital time requires a separate choice. Native analog installation still requires a compatible hands template.

Home has one-tap sync, a compact watch status link, and a Faces shortcut. Use the sliders to choose the default reading or retry missing readings. In Device, use the title to go back. No firmware changes.

Run `bash tests/local.sh` for the synthetic fixtures. To repeat the seven-layout check with your local pack, compile the same Java fixtures and run `RepeatInstallTest` with the original ZIP path as its argument. Phone previews and simulated transfers still require a wrist check.

## 0.1.59 • Watch signatures and selected animation updates

The owner reported a successful Voyager installation on an Optimus 2 Pro with 0.1.58. The 0.1.59 replacement path needs its own wrist test. AURA now uses centred lettering clear of the stacked hour and minute ring. For upper and lower clocks the signature goes on the opposite side. Gallery animations, watch previews and their exported watch layers use the same mark. Rendering reuses frame and row buffers.

In **Faces → Try motion on watch → Send to watch → Check slot**, the current writable animation is offered first, even when a free ID exists. Choose **Update current**, then **Apply to ID**. If you change the face on your watch with this list open, tap **Refresh watch selection**. You can also choose another writable animation by ID. **Add as new** is a separate action. Aura checks IDs and flags again before writing. A refused in-place attempt stops without deleting a face or trying another ID.

For a locked active animation, **Switch first** keeps its ID selected. Temporarily choose another face on your wrist and check the pinned ID again. If the watch refuses updates, an inactive, removable animation has a separate **Reinstall options** confirmation. This permanently deletes that animation and can leave the slot empty if upload fails. The app rechecks removal and never automatically retries. Non-animation faces are excluded from this picker. A matching ID cannot prove new artwork or playback, so verify both on the watch.

## 0.1.58 • Experimental motion install repair

In 0.1.56 and 0.1.57 the WF header pointed to the end of the entire file. The animation section starts earlier, immediately after the base resources. The encoder now preserves that boundary at byte 48. The outer transfer still uses the total file size and verifies all bytes. A separate test reader follows the embedded offsets and rejects the old layout even with a recomputed checksum.

With a paired Optimus 2 Pro, go to **Faces → Digital → Voyager → Try motion on watch → Send to watch → Check slot**. The test sends a standalone dynamic face to a rechecked free ID. It never issues a removal or retries automatically. If no slot is available, stop. The still photo workflow retains its existing explicit replacement rules.

Wait for two list checks after the transfer and confirm actual movement on the watch. If the watch rejects the file, stop and open **Settings → Watch face studio → Watch & template settings → Last install report**. The report includes the sizes, target ID and watch reply codes. A successful transfer or listing cannot confirm playback. This candidate needs a physical watch test.

## 0.1.57 • Voyager clock consistency

Digital presets use the same layout, markers, dial and colour across the gallery, motion editor and still editor. Voyager opens with stacked bold peach digits. The A9504 clock uses one tint for both lines. Its final font and positioning require hardware confirmation. Custom colours stay in Studio.

## 0.1.56 • A9504 motion test

Faces → Crown or Digital → Try motion on watch builds an experimental WF file with ten 466 px PA frames, a frame index and a live digital clock. Playback and timing require a physical watch test. Crown hands remain phone-only. No automatic still retry. Use a disposable photo slot because the existing replacement process may delete the old photo before an upload fails. Keep the original artwork separately. MP4 export remains independent.

## 0.1.55 • Glass navigation and clock colours

The compact floating dock uses a blurred backdrop, a translucent selection and accessible icon labels. Settings opens live Moonrise, Voyager and Calibre previews. Clock colour uses ARGB byte order for A9504 templates. Gallery stills start with the saved Studio colour and offer a per-transfer override. The lower clock preview places the date above the time. Verify final colour on hardware after installation.

## 0.1.54 • Apply a gallery frame

Open Crown or Digital and select Apply still to watch. Scrub the six-second animation, position the native digital clock and review before transfer. The app renders only the background and keeps the existing A9504 photo validation and replacement confirmation. Returning restores the previous Custom draft. Animated installation and live analog hands are unsupported by this transfer path.

## 0.1.53 • Signature motion

Faces opens 50 Crown and 50 Digital animated presets. Each combines one of ten motion families with a dial treatment. Search, save and preview local time on the phone. Export six seconds of motion without clock digits or hands as a silent MP4. The video is artwork, not an installable A9504 package. Custom still uses the existing photo transfer. Violet glass navigation returns with reduced motion support.

## 0.1.52 • Violet studio

Material 3 styling, compact navigation and direct access from Faces. The editor and upload share the same photo crop, markers and signature. Digital clock placement approximates the hardware. Original white keeps the native font. Other digit shapes and tint are experimental on A9504. Three analog styles are for phone previews and PNG snapshots only. Switch away from an active photo on the watch. Aura detects the switch and still requires confirmation before permanent deletion. There is no scheduled device switching.

## 0.1.51 • Check faces by ID

Compare IDs and full status flags independently of row order. The read-only check samples the list twice and reports any difference. A changed count, ID, flag or invalid entry stops replacement. Hardware validation pending.

## 0.1.50 • Removal status check

After REMOVE 33, request the list once and report whether the target remains. No automatic retry, second deletion or upload on this path. Allow read-only inspection after an uncertain result. Skip removal while phone call audio is active. Hardware testing pending.

## 0.1.49 • Live face check

With an active photo, keep the prepared design while checking the list every three seconds for up to a minute. Only a confirmed switch unlocks the picker. No automatic selection or deletion. Save the preview background as a 466 × 466 PNG for manual use in Fastrack Custom.

## 0.1.48 • Confirmed photo replacement

When a photo is present, only the sole inactive removable photo is eligible. Explicit confirmation permanently deletes it before installation. Aura rechecks the selected face before deletion and the remaining list afterwards, then requests the freed ID once. A rejected installation can leave the slot empty. There is no rollback. Hardware validation pending.

## 0.1.47 • Existing photo face

If a Photo is listed, only a single verified inactive removable Photo may be targeted. After confirmation and a second list check, Aura requests an experimental in-place update without a delete command. A rejected request stops without fallback. The watch may still overwrite artwork. No hardware confirmation yet.

## 0.1.46 • Face list parsing

Compare the declared list entries on every read. Extra bytes after the entries no longer block selection or verification of a freed slot. Truncated or changed records stop the operation. Hardware testing pending.

## 0.1.45 • Full watch face list

Choose one inactive removable face and confirm permanent deletion. Aura checks the full list again, requests removal once, checks the remaining IDs and flags, then uses the free-slot upload. Cancellation before confirmation sends no removal. A failed upload can leave the old face permanently lost. No rollback or automatic retry. Hardware validation pending.

## 0.1.44 • Aura violet

Home and Device share the sync picker and face shortcuts. The floating dock uses a clipped blur of the underlying page on hardware canvases. Studio adds photo framing, dimming, markers and a remembered watch clock position. HWT artwork import accepts accessible background images only. No foreign package is sent to the watch. When full, only a verified inactive removable photo slot can be explicitly selected for experimental replacement. The face may be lost if transfer fails.

## 0.1.43 • Home and watch faces

Home shows the current watch, day-specific steps, latest sleep, and a configurable grid of dated readings. Tap the avatar for an optional local display name. Open Device for pairing and controls. Faces offers offline design search, bookmarks and recently used backgrounds. Studio separates artwork controls from transfer diagnostics. The A9504 template still supplies the final watch clock.

## 0.1.42 • Optimus 2 Pro WF templates

Import the original custom_FT_A9504.zip in Watch face studio. Only the reviewed archive digest is accepted. Templates remain on the phone. Choose one of seven layouts and either the original file or the Studio background. Custom mode rebuilds the 466 px and 262 px PA images inside the WF file, preserves the native font resources and recalculates the sum. The phone clock overlay is approximate. Physical installation and rendering are experimental. A free slot is required. Do not delete a face to test.

## 0.1.41 • Complete DATA windows

At MTU 247 the compact 669172-byte dial stalled after 667570 confirmed bytes. For a ten-packet window, 239-byte payloads now give 280 complete windows. No file padding or blind retry. The final acknowledgement has up to 45 seconds. An absent response stops before VERIFY. This tests a transfer hypothesis only. Installation compatibility still needs a real watch.

## 0.1.40 • Explicit free dial ID

Aura proposes the first unused positive ID within the reported capacity. Both OPEN and FINISH carry the same ID. Duplicate, invalid or ambiguous inventories stop the transfer. After confirmation a fresh list must still match. The last report includes the requested ID and distinguishes a different listing. Replacement remains disabled. Watch installation is experimental. A matching listing still requires visual verification.

## 0.1.39 • Experimental compact clock and installation checks

A phone transfer can finish while the watch subsequently rejects the design. Studio now uses a smaller file with a single shared digit set over an opaque clock panel. The test requires a free slot and blocks replacement. This layout is unverified on physical hardware. After a successful FINISH response Aura waits 12 seconds and queries the installed IDs once. A new listing does not prove rendering works. Check the watch display. Last install report stores the latest transfer result locally for this watch, starting with this build. Do not resend after failure.

## 0.1.38 • Check watch faces

In Watch face studio, Check watch faces reads the reported capacity and installed IDs without opening a transfer. A lower count after an unsuccessful installation may indicate an empty slot. Sending now requires confirmation even with room available. Aura repeats the list query before opening and stops if the list changed. Replacement choices are disabled while there is room. The last requested replacement ID is remembered per watch from this version onward. This does not back up or restore a removed design.

## 0.1.37 • Watch face file handshake

Aura checks the 27F7 subscription before opening a dial. After the watch accepts, Aura waits 900 ms, sends the file header once on 27F6 and waits up to 30 seconds. Matching D1 replies can arrive on any of the five subscribed watch channels. The expected command, status and data acknowledgement checks still apply. Timeouts show the Bluetooth callback state and notification counts without logging message contents. Wait for the watch to exit transfer mode and reconnect after a stalled transfer. No automatic retry or deletion. Physical compatibility remains experimental.

## 0.1.36 • Full watch face slots

When the list matches the reported capacity, Aura pauses before opening a transfer. On replacement-capable watches, choose a removable inactive face and confirm the specific ID within 90 seconds. The watch list must still match on a second read. No automatic eviction or separate delete command is sent. Cancel if the ID is unfamiliar. Replacement can permanently remove the chosen design. This protocol path is experimental and has only been simulated.

## 0.1.35 • Settings during background sync

Opening Settings gives manual actions a 20-second head start over scheduled reads. A confirmed change can wait up to 45 seconds for a reading, alert or previous command. Full sync yields between metrics and resumes after the change. Cancel a waiting change in Settings. Disconnect clears pending edits. The app never retries an unconfirmed setting automatically.

## 0.1.34 • Watch face negotiation and wrist reminders

Aura reads dial capabilities before opening a transfer. Watches advertising extended support receive the photo type and size on open and finish. A refusal stops the transfer. Capture the format, watch code and confirmed bytes if it fails. Physical Optimus 2 Pro compatibility remains experimental.

Send now can wait up to one minute for the current watch task. Cancel it from Wrist reminders. Disconnect discards the pending message. Aura never resends an unconfirmed write automatically. Check the watch display for delivery.

## 0.1.33 • Saved readings, QR setup and Face store

Fitness keeps the last valid watch value and date visible while waiting, after a failed sync and after an older response. A saved reading can be old. Stress supports an explicit history read and a bounded retry of a rejected Bluetooth write. The parser accepts an omitted stress byte count only for an exact, checksum-verified payload. Physical verification remains pending. Blood pressure has a separate manual notebook for each watch profile. No automatic blood pressure reading is available.

Watch → Scan watch QR uses the camera on demand or a selected image. Aura handles identifiers locally, never opens QR links and checks live BLE results against the supported watch names. Confirm the watch before pairing. A vendor download link may require selecting a nearby device. Android and watch approvals, vendor verification and optional calling setup remain separate.

Settings → Face store generates six styles with new colour and shape variations. Tap a design to save it on the phone, export its PNG background or customise in Studio. The gallery works offline. Direct dial transfer remains experimental.

Building requires curl and sha256sum. The build fetches ZXing Core 3.5.3 from Maven Central and verifies a pinned SHA-256. For offline builds place the matching jar in out/zxing-3.5.3.jar. See assets/ZXing.txt for the Apache license.

## 0.1.32 • Experimental digital watch faces

In **Settings → Watch face studio**, choose Orbit or Stack, a photo, font, signature and colour. Tap **Send to watch** to see the exact artwork and sample digits. The phone preview includes extra date and second effects. The installable design has four time digits. Classic stays on the phone. Review the warning before **Send now**. A custom slot may be overwritten or appear blank. Test with a non-sensitive photo.

Transfer requires a paired Optimus 2 Pro (564/801), at least 30% reported charge and an idle connection. Keep the watch nearby. Aura checks the dial list, uses the photo dial operation, checks offsets and acknowledgements, and waits for file verification and completion. It never retries automatically, sends a standalone delete command, forces activation or writes firmware. A completion reply cannot confirm correct display or time. Inspect the watch and its face picker. If rejected, capture the stage and status before reconnecting. Do not retry a failed install repeatedly.

This is an experimental 466 × 466 TouchGUI RGB565 layout. The container and protocol are based on [TouchGUI interoperability notes](https://github.com/atoms19/silence-for-noisefit/blob/main/docs/silence-os/08-watch-file-transfer.md) for a different device. The slot, parser, preview size and digit mapping have not been validated on the Optimus 2 Pro. A dial list reply alone does not establish support. The file checksum uses MD5 as required by the device protocol.

## Activity calendar

Open **Fitness → History → Activity calendar** and select a date to review saved steps, heart rate, SpO₂, sleep and stress offline. A dot marks saved readings and a check marks days meeting the current step goal. Each date contributes its latest valid saved total once. The monthly average includes recorded zeroes and excludes days without a step total. Missing days break the monthly streak. Select Today to return to the current month. No changes to watch settings or stored records.

## 0.1.31 • Connection and sync feedback

Original vector rings indicate connection and saved-record reads. A mint check means all requested replies for that operation were accepted. An amber mark indicates missing data or setup needing attention. A saved sample may be older than the phone read. Open **Fitness → Sync details → Retry missing** after an incomplete group read. **Settings → Reduce motion** disables status and navigation animations.

History comparisons load only when opened. The app samples signal strength less often outside Lab and keeps health scheduling separate. Existing watch profiles, local records and lower button diagnostics remain available. Physical watch validation is pending.

## 0.1.30 • Lower button test

Connect the Optimus 2 Pro, then open **Lab → Lower button test**. Start on the watch face. Follow six prompts of six seconds each. Leave the watch still, press once, return to the face, press once, return again and press once. The test compares exact events on existing BLE subscriptions and external Android key events. It looks for a repeated event in all three press windows and none of the control windows. Changing packet values, unrelated devices and timing can affect the result. Only counts and candidate channels appear on screen. The test sends no remapping commands and cannot open the watch calculator. Closing the test resumes automatic reads.

## 0.1.29 • Wrist tools

Open **Alerts → Walk mode** and choose a step goal. Wait for the first watch total before walking. The app compares saved totals for today, so delayed watch updates can affect the estimate. Finish after the last count arrives. Recent walks retains five local summaries per watch. Counter resets, midnight, disconnects, two minutes without valid data and a four-hour limit end the session.

**Alerts → Wrist reminders** supports manual messages and opt-in repeats every 30–120 minutes. Text is limited to 48 UTF-8 bytes and stored locally per watch. Reconnecting restarts the interval. Scheduled reminders skip 22:00–07:00 local time. Focus is a separate one-shot timer. A watch reply does not guarantee a visible alert. Check the paired watch before relying on any timer. No phone notification access is needed.

**Settings → Watch face studio** adds a live phone preview, editable signature and PNG background export with the clock removed. Direct dial installation is unavailable. Real-device validation is pending.

## 0.1.28 • Manual watch clock

Settings → Watch date & time shows the phone date and zone. Send now samples the current local clock once, only for a paired, idle Optimus profile (model 564, protocol 801). A reply is not a readback. Compare the actual watch display with the phone. No automatic writes, retries or changes to the phone clock. Compatibility is experimental. Tests cover frame structure, session checks, timeouts and the disconnected UI. The manufacturer APK is not part of this project.

## 0.1.27 • Fastrack reliability and phone tools

Fitness → Sync details separates the last full read from the latest result for each metric. Empty or incomplete pulse and sleep responses get one additional attempt per request. A partial scheduled sync can still retry the missing set once. Foreground standard reads are serialized before vendor setup. Refresh requests the battery on an established verified session.

Set a phone-side goal, switch to yearly trends and export saved history as CSV. CSV contains personal readings in plain text. Choose a private folder. Watch record dates and phone save times are distinct. CSV is for analysis, not database restore.

Settings → Watch face studio renders a design on the phone with a gallery photo, colour, font and layout. Export a static PNG. Direct installation on watch, firmware edits, button remapping, sleep stages, live sensors and vendor weather/time writes are unsupported. Physical validation is pending.

## 0.1.26 • Watch compatibility

Lab → Explore watches → Find BLE devices lists Android-paired BLE devices and nearby connectable results for 15 seconds. Select your own watch. The temporary reader asks only for standard battery level, manufacturer, model and firmware characteristics with read access. It closes after the check or when you leave. Results are local and transient. Nearby devices may include non-watches. Do not approve unexpected pairing prompts.

Full control remains limited to the Optimus 2 Pro profile with model 564 and protocol 801. The explorer does not send control commands, change a watch face, sync health or replace the saved device. Real-device testing is pending. The package and release key are unchanged from 0.1.25.

## 0.1.25 source update

The original Aura Wear package now includes Auto steps & stress, full sync scheduling, battery refresh, reconnect handling and daily, weekly and monthly trends. Enable tracking in Fitness after connecting. Steps and saved stress are checked about every 20 seconds and 1 minute while open, or 2 and 5 minutes in the background. Android scheduling and watch availability affect timing. Device verification is pending. This build excludes phone notification access.

The 0.1.25 series starts with a new signing identity and cannot update archived 0.1.24 in place. Keep the original installation and its storage. Preview app histories are separate. Screens below show 0.1.24.

## Compare saved records

Open Fitness → History → View saved readings. Choose a metric and use Older readings to browse the full local list. Each entry compares with the previous save for the same watch and metric, including across pages. Step counts from different dates are separate totals. A failed sync leaves the current value blank and labels any last saved record separately. Reconnecting cannot import another installation’s private database. Keep older apps and their data until migration is available.

## Explore the app

<p>
  <img src="docs/screens/Watch.png" width="31%" alt="My watch on a fresh installation">
  <img src="docs/screens/Fitness.png" width="31%" alt="Fitness sync controls">
  <img src="docs/screens/Alerts.png" width="31%" alt="Notification forwarding options">
</p>

Captured on an Android 14 emulator without a paired watch. [Settings](docs/screens/Settings.png) · [Connection lab](docs/screens/Lab.png) · [Release notes](docs/0.1.24.md)


| Tab | What you can do |
| --- | --- |
| Watch | Check battery and connection status, locate the watch and inspect calling setup. |
| Fitness | Sync stored readings and browse per-watch history. Sleep duration has a separate read command. |
| Alerts | Send a fixed test alert. |
| Settings | Adjust supported watch controls after pairing. |
| Lab | Find your watch, confirm its identity and diagnose the Bluetooth connection. |

The supported device family is FT_A9504 / FT_38153. The app checks model 564 and protocol 801 before sending control requests. See [device notes](docs/earlier-notes.md) for pairing behavior and known limitations.

## Connect your watch

- Only install a matching signed update over the existing app. The application ID is `in.aurawear.lab`. Do not uninstall or clear storage to solve an update error.
- On first use, open Lab and select your own watch. Android Bluetooth calling is separate from the BLE data link.
- In Fitness, choose **Sync health** for activity, heart rate, SpO₂ and stress. Use **Read sleep duration** separately. **Read saved stress** reads the most recent usable entry from a watch response. It does not start a sensor.
- Consecutive identical snapshots are skipped. History is private to the installation, indexed by watch address. The watch record date and phone save time have different meanings. App data and personal measurements are not in this repository.

## Build and test

For a quick check on Linux, install Python 3 and JDK 17 or 21. The first command runs Java suites and simulations covering Bluetooth sessions, persistence and SQLite history. The second checks all 25 archived APKs.

```sh
bash tests/local.sh
python3 tests/archive.py
```

### Android build


Use Linux with Bash, zip, Python 3, JDK 17 including keytool, Android SDK platform 35 and Build Tools 35.0.0. Set ANDROID_HOME to the SDK directory. Alternatively set BUILD_TOOLS to the build tools directory and ANDROID_JAR to the platform jar. The workspace fallback uses sibling android-15 and android-35 folders.

```sh
bash test.sh
```

This runs the local tests, compiles Java and resources, packages the APK and verifies its signature. No Gradle or vendor APK is needed. The local test output is out/emulator-only.apk. Never distribute it. To build without running tests, use bash build.sh.

**Signing matters.** Fresh builds generate a new local test key. A different signing certificate cannot update the installed test app. Run `bash build.sh update` to produce `out/AuraWear-0.1.44.apk` and its checksum. A certificate mismatch stops the build. Use a protected copy of the 0.1.25 release PKCS12 with AURA_KEYSTORE and AURA_STORE_PASS in your local environment for compatible updates. Do not commit the key or password. Check the installed-build signer fingerprint against docs/continuity.md before distributing. The old test certificate is archived for reference.

## Project map

- Main, Face, GlassPager and Swipe implement the interface. AudioPanel monitors Android call profiles.
- WatchLink owns the foreground connection, retries and notification delivery. TgSession serializes requests. Health and Metric parse and format readings. HealthLog stores successful snapshots.
- WatchSettings contains the user-confirmed controls. Relay and AlertStore are historical sources excluded from the current APK.
- tests contains Java fixtures, simulated GATT tests and a SQLite reopen test. See [continuity notes](docs/continuity.md) and [historical notes](docs/earlier-notes.md).

## Known limits

Status, stored SpO₂, heart rate, activity and calling worked in earlier device tests. Stress in 0.1.24 is experimental. Check a fresh result on the watch, sync twice and confirm changed records after reopening. If the watch has no saved stress value, the app does not fabricate a score. This app does not perform firmware updates, resets, or full watch backups.

## Privacy and contributions

The app stores history on the phone. Treat copied Bluetooth reports as private. Read [security and privacy](SECURITY.md) before sharing diagnostic information. See [the contributor guide](CONTRIBUTING.md) for test expectations and [release checklist](docs/release.md) for signing and device verification.

## License and credits

Copyright 2026 PritamLabs. Aura Wear is free software distributed under the [GNU General Public License, version 3 only](LICENSE) (SPDX `GPL-3.0-only`), without warranty. Product names belong to their respective owners. The [interoperability notes](docs/earlier-notes.md) describe how device behavior was investigated. The manufacturer’s app is excluded from this repository.
