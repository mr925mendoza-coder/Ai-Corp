# SuperViz Camera Upgrade

This update is intentionally limited to SuperViz's camera workflow. The rest of the app's feature behavior was left unchanged. The only app source/configuration edits are in `capture/ui/SchematicCamera.kt`, the SuperViz camera callback in `MainActivity.kt`, and app version metadata in `app/build.gradle.kts`.

## What changed

SuperViz's CameraX preview now samples one low-resolution frame about once per second into memory. When the user asks a voice question, the newest frame (if it is no more than three seconds old) is sent with that question to Gemini. A frame is therefore available without tapping Snap picture. This uses still-frame requests; it is not continuous video streaming, and preview frames are not saved to disk.

Snap picture remains available. A snapped photo is saved under the app-private `filesDir/superviz-gallery/` folder and attached once to the next SuperViz voice question. The new Open AI Corp private gallery action lets the user view those saved photos inside the camera flow. The photos are not written to MediaStore or the device's shared Photos/Gallery, and no shared-storage permission was added.

## Verification and boundaries

The debug APK built successfully; all 19 JVM unit tests passed and lint passed with 23 warnings and 1 hint. No emulator or physical-device camera, microphone, network, or gallery test was performed. See `SUPERVIZ_CAMERA_RELEASE_MANIFEST.md` for APK identity, checksum, signing, and install notes.
