# AI CORP — Import Fix Pack + Camera/Button Update

## What changed

The supplied `Importfixcodepack.zip` was applied to the Round 2 source and built. The parser now tries canonical strict decoding, then normalizes the known flat return shape (`targetId`, top-level `filesModified`, missing payload defaults). A return without an envelope is now filed as raw and flagged unvalidated for commander review instead of being rejected at import. Stuck handoffs can be explicitly discarded from the capture and error views. The capture sheet no longer covers the dashboard merely because a handoff is awaiting return; tap the queue card to open capture, while processing/review states still open the sheet.

The dashboard now has independent actions: Settings opens provider/persona settings; tapping the ChatGPT, Gemini, Muse, or Manus station opens the dispatch composer with that agent selected; the queue card opens return capture when a handoff is pending; the bottom Prepare button opens the composer; and a separate camera icon in the home header opens the camera directly. The Sift node remains informational because the conditional sift engine is not implemented. Empty release/queue panels remain status displays, not fake buttons.

The dispatch composer has a “Take schematic photo” action and the separate Home camera shortcut. They open an in-app CameraX preview, request CAMERA permission when required, capture a photo, resize/compress it, and attach the image data to the outgoing handoff envelope. If an image file comes back in a return envelope, approval decodes its data URI and writes real binary image bytes. Speech text input and TTS readback from Round 2 are retained.

## Verification

The final `assembleDebug`, `testDebugUnitTest`, and `lintDebug` run completed successfully. Five local unit tests pass, including normalized flat-envelope parsing and binary image commit behavior. A broad `sk-` search reports a compiler-generated R8 lambda identifier containing that substring; inspection confirmed it is not a credential. The `AIza`, `EAA`, `AKIA`, and PEM searches had no matches. The APK has not been run on a physical Android device or emulator in this environment; therefore camera permissions, actual hardware preview/capture, platform speech recognition, TTS voice availability, and end-to-end cross-app return handoff are compiled but not device-validated. APK is debug-signed.

## Still out of scope / not claimed

The fix pack itself labels SAF workspace/current_state.json, persistent Settings catalog/personas, and the station-as-connections automation engine as future work. Automatic AI app launch/control, live provider connections, full queue orchestration, conditional sift execution, release import/install, and the complete schematic readback-by-voice function are not implemented. The schematic photograph is attached for the agent, but the app does not vision-analyze or speak a transcription of the image. Dispatch still uses Android's share chooser/manual courier. Do not infer that every informational status card is an action: stations, queue, Settings, dispatch, and camera now have distinct behavior; release and Sift cards are deliberately displays.
