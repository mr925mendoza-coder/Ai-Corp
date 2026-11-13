# Tepeu Dispatch SuperViz Photos — Release Manifest

**Variant:** Android debug APK  
**Build command:** `bash ./gradlew --no-daemon testDebugUnitTest lintDebug assembleDebug`  
**Build result:** Successful.

## APK identity

| Property | Value |
|---|---|
| Filename | `AI-Corp-v0.6.0-Tepeu-Dispatch-SuperViz-Photos-debug.apk` |
| Package | `com.aicorp.studio` |
| Version code / name | `6` / `0.6.0-tepeu-dispatch-gallery-access` |
| Minimum / target SDK | 26 / 36 |
| APK SHA-256 | `96a35f1ee8b5f9f54ed66ac4edab5ea47c7dabd98cbfe569d513b3cfdecf603c` |
| Debug signer SHA-256 | `9d63f1f3c7d26169576543a6b3064c870e370ff5aebc91c94360983bafd9798e` |

The signer matches the v0.5.0 Tepeu dispatch/gallery debug APK, so this build can update that build in place while preserving app data. This is a debug build, not a Play Store release.

## Behavior and verification

The dispatch screen offers **Add from SuperViz photo gallery**, reusing the app-private camera gallery and allowing multiple photos to be selected for the outbound handoff. Existing Tepeu attachments are preserved and duplicate file paths are removed. Schematic photo capture remains available as a separate option. The Tepeu chat picker continues to select one photo.

All 19 JVM unit tests passed with 0 failures, 0 errors, and 0 skipped. Android lint passed with 24 warnings and 1 hint. Package/version and signing were checked using Android SDK `apkanalyzer` and `apksigner`. No emulator or physical-device runtime test was performed.

Application source changes for this increment are in `SchematicCamera.kt`, `TepeuArchitectOffice.kt`, `OutboundDispatchCard.kt`, and app version metadata in `app/build.gradle.kts`.
