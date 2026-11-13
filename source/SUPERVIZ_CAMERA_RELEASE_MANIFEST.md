# SuperViz Camera Update — Release Manifest

**Build:** 2026-11-10 21:33 local time  
**Variant:** Android debug APK  
**Result:** `testDebugUnitTest`, `lintDebug`, and `assembleDebug` succeeded.

## Artifact identity

- **APK:** `AI-Corp-v0.3.0-SuperViz-Camera-debug.apk`
- **Package:** `com.aicorp.studio`
- **Version code / name:** `3` / `0.3.0-superviz-live-gallery`
- **Minimum / target SDK:** 26 / 36
- **Size:** approximately 23 MB
- **APK SHA-256:** `4ebb1370b6d3f5fb5367fe62ee1d37c549537cd3389e1eed31e4f6dc20cb34cf`
- **Debug signer SHA-256:** `9d63f1f3c7d26169576543a6b3064c870e370ff5aebc91c94360983bafd9798e`

The new certificate matches the previously delivered `0.2.0-v1.9` debug APK, so this build can update that delivered APK in place while retaining its app data. It does **not** match the older APK downloaded from the AI Corp Drive folder; Android will reject an in-place update over that older binary. Uninstalling the older binary would delete its app-private data. This is a debug build, not a Play Store release.

## Camera behavior

CameraX `ImageAnalysis` samples preview frames at roughly one per second and retains only the newest frame in memory. A recent frame is attached when the user asks SuperViz a spoken question, without requiring a snapshot. Frames are not uploaded continuously and are not persisted unless the user taps Snap picture. A snapped image is stored in the app-private folder `filesDir/superviz-gallery/`, appears in the in-camera private gallery, and is attached to the next SuperViz question. The gallery is not the system shared photo gallery.

## Build and verification

Build command:

```text
bash ./gradlew --no-daemon testDebugUnitTest lintDebug assembleDebug
```

- JVM unit tests: **19 passed, 0 failed, 0 errors, 0 skipped**.
- Android lint: **passed**, with 23 warnings and 1 hint (including existing dependency/deprecation notices and the legacy CameraX resolution API).
- APK identity and version were checked using Android SDK `apkanalyzer`; signature was checked using `apksigner`.
- No emulator or physical-device runtime testing was performed. Live camera frames, camera permission flow, voice recognition, Gemini network responses, gallery rendering on device, and update installation remain unverified on hardware.

Only `SchematicCamera.kt`, the SuperViz camera callback in `MainActivity.kt`, and release version metadata in `app/build.gradle.kts` were changed in application code/configuration for this camera feature. No unrelated app feature was intentionally modified.
