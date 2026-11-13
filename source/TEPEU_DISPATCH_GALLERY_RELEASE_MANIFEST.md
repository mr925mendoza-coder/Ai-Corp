# Tepeu Dispatch and SuperViz Gallery Fix — Release Manifest

**Variant:** Android debug APK  
**Build command:** `bash ./gradlew --no-daemon testDebugUnitTest lintDebug assembleDebug`  
**Build result:** Successful.

## APK identity

| Property | Value |
|---|---|
| APK filename | `AI-Corp-v0.5.0-Tepeu-Dispatch-Gallery-debug.apk` |
| Package | `com.aicorp.studio` |
| Version code / name | `5` / `0.5.0-tepeu-dispatch-gallery` |
| Minimum / target SDK | 26 / 36 |
| APK SHA-256 | `462875255415c8ddda97f0e9c665dd4f4a2411c0e27def196ec2739590b2f206` |
| Debug signer SHA-256 | `9d63f1f3c7d26169576543a6b3064c870e370ff5aebc91c94360983bafd9798e` |

The signing certificate matches the v0.4.0 Tepeu/SuperViz debug APK, so the new APK can update that build in place while preserving app data. This is a debug build, not a Play Store release.

## Changes

The dispatch sheet has an independently scrolling task editor/attachment area and a reserved receiver-selection/Dispatch control area. The sheet is height-bounded and IME-aware, and long command text is capped at four visible lines.

SuperViz capture and Tepeu's picker now use a shared private-gallery directory helper. The Tepeu picker scans on open, supports refresh/retry, lists supported non-empty image files, and shows the folder path or a scan error when it cannot find/read the gallery.

## Checks and limitations

All **19 JVM unit tests passed** with 0 failures, 0 errors, and 0 skipped. Android lint passed with **24 warnings and 1 hint**. The APK package/version and signer were checked using Android SDK `apkanalyzer` and `apksigner`. No emulator or physical-device runtime validation was performed.

Application changes were limited to `OutboundDispatchCard.kt`, `SchematicCamera.kt`, and version metadata in `app/build.gradle.kts`; the preceding Tepeu photo-attachment/chat behavior remains in the source tree.
