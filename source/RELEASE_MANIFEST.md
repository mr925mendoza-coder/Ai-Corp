# Ai Corp v1.9 Update — Release Manifest

**Build date:** 2026-11-06 19:23 PDT  
**Variant:** Android debug APK  
**Result:** Build, unit tests, and lint task completed successfully.

## APK artifact

- **File:** `AI-Corp-v0.2.0-v1.9-debug.apk`
- **Package ID:** `com.aicorp.studio` (preserved from the existing app)
- **Version:** code `2`, name `0.2.0-v1.9` (baseline: code `1`, name `0.1.0`)
- **Minimum / target SDK:** 26 / 36
- **Size:** approximately 23 MB
- **SHA-256:** `894cf8615eac5f15b733ed615e50d2fc4cd052a26826304a363b4e7736cd4cdd`
- **Signing certificate SHA-256:** `9d63f1f3c7d26169576543a6b3064c870e370ff5aebc91c94360983bafd9798e` (Android Debug)

The existing Drive APK also uses an Android Debug certificate, but its certificate SHA-256 is `bf7ac7ab780fd1651184c0cc618ac86e844bd15cd22fade63164b0f449b1da94`. **The certificates do not match.** Android will reject this artifact as an in-place update over that installed APK. No signing keystore or key properties were found in the source archive, extracted source tree, or top-level AI Corp Drive folder. Re-signing with the original private key is required for a data-preserving in-place update. Otherwise, back up any app-private data before uninstalling the old build; uninstalling deletes that app-private data. This is a debug build, not a Play Store release.

## Verification evidence

The build command was:

```text
bash ./gradlew --no-daemon testDebugUnitTest lintDebug assembleDebug
```

Gradle completed successfully. **19 unit tests passed; 0 failures, 0 errors, 0 skipped.** `lintDebug` passed with **22 warnings and 1 hint**, including dependency-version suggestions and existing API/deprecation checks. The build log and lint report are included in the ZIP package.

APK metadata was checked with Android SDK `apkanalyzer`; the signature was verified with `apksigner`. The SHA-256 above is for the standalone APK delivered in the package. The untouched baseline also passed `testDebugUnitTest`, `lintDebug`, and `assembleDebug` before source changes.

No emulator or physical-device runtime test was performed. Camera, microphone/speech, accessibility automation, external agent app behavior, SAF file operations on a real document provider, and Android installation were not device-verified.

## Scope and remaining limitations

This is a focused v1.9 compatibility update, not a complete implementation of every v1.9 system described by the master specification. The durable task record and workspace-state improvements are implemented, but the application still retains a single open return slot; the task ledger preserves multiple task records but does not provide concurrent active missions. Choosing a SAF workspace stores governance state there, while project source files, releases, and Autopilot run files still use app-private storage. Full SAF-backed project I/O, verified autonomous app-to-app dispatch/return, device-tested Accessibility behavior, complete release-pipeline provenance/retention, and complete persona/provider settings are not established by this build. Existing camera and Tepeu functions remain as supplied; no Tepeu 3D or camera donor assets were imported or modified.

## Preserved inputs

- Source archive SHA-256: `7d772a21e6600b360b323de589a83a9807822ae1a52a545afe9167102314e66b`
- Master spec SHA-256: `63486f843c0507c19592053d77bad6ce28bc9240138c640a10f8698a84070e19`
- User-uploaded SDK pack SHA-256: `7139a9cf5753053eb9da12dbb5c1912b7b556baccdfb62943e865d1ce0261467`
- Baseline APK SHA-256: `583b5079cb57aed09d3acbc01e491924f4eba6aa885d5d3ea839a7970925ab7b`

The original source archive, the baseline APK, and the uploaded SDK pack were preserved unchanged. The SDK pack used for this build was the user's local upload; no SDK archive was downloaded from Drive.
