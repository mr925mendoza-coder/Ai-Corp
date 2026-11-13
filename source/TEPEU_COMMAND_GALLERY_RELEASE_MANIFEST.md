# Tepeu Command and Gallery Update — Release Manifest

**Build:** 2026-11-10 22:41 local time  
**Variant:** Android debug APK  
**Result:** `testDebugUnitTest`, `lintDebug`, and `assembleDebug` succeeded.

## Artifact identity

| Property | Value |
|---|---|
| APK | `AI-Corp-v0.4.0-Tepeu-Gallery-debug.apk` |
| Package | `com.aicorp.studio` |
| Version code / name | `4` / `0.4.0-tepeu-gallery` |
| Minimum / target SDK | 26 / 36 |
| Size | Approximately 23 MB |
| APK SHA-256 | `1a75250eea59ad769c28b2ab9876f988763dcd9debbbb57378df01c651ab7be4` |
| Debug signer SHA-256 | `9d63f1f3c7d26169576543a6b3064c870e370ff5aebc91c94360983bafd9798e` |

The signing certificate matches the previously delivered v0.3.0 SuperViz camera APK, so this build can update that APK in place while retaining app data. This is a debug build, not a Play Store release.

## Implemented behavior

The dispatch assignment card now scrolls vertically, and the command field shows at most five lines at once; longer text can be scrolled inside the editor so the agent choices and dispatch button remain reachable.

Tepeu can open a picker for one JPG in the existing app-private `filesDir/superviz-gallery/` folder. The selected photo is sent with Tepeu's next chat message through `GeminiNativeAgentClient.sendVision`, and remains available to accompany the next Tepeu dispatch until removed. Selecting a photo does not copy or export it. No shared-media/storage permission was added, and images remain outside Android's shared Photos/Gallery.

## Build and verification

The build command was `bash ./gradlew --no-daemon testDebugUnitTest lintDebug assembleDebug`. It completed successfully: all 19 JVM unit tests passed, and Android lint passed with 23 warnings and 1 hint, including existing dependency/deprecation notices. APK package/version and signing were checked with Android SDK `apkanalyzer` and `apksigner`.

No emulator or physical-device runtime testing was performed. Gallery selection, image upload/analysis, long command editing with the keyboard open, and update installation remain unverified on hardware.

Application code/config scope was limited to `OutboundDispatchCard.kt`, `SchematicCamera.kt`, `TepeuArchitectOffice.kt`, `AiCorpDashboard.kt`, `MainActivity.kt`, and release version metadata in `app/build.gradle.kts`.
