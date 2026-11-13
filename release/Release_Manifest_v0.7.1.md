# Release Manifest — AI Corp v0.7.1 PonyX Return Leg

| Field | Value |
|---|---|
| Application ID | `com.aicorp.studio` |
| Version name | `0.7.1-pony-x-return-leg` |
| Version code | `8` |
| Build variant | `debug` |
| APK | `AI-Corp-v0.7.1-PonyX-Return-Leg-debug.apk` |
| APK SHA-256 | $(cut -d' ' -f1 "/home/ubuntu/ai-corp-work/AI-Corp-v0.7.0-Tepeu-Unified-Agent/release/SHA256SUMS.txt") |

## Verification

The supplied SDK pack passed its SHA-256 manifest. The final source was verified with:

`bash ./gradlew --no-daemon clean testDebugUnitTest lintDebug assembleDebug`

Result: `BUILD SUCCESSFUL`. Unit tests, lint, and debug APK assembly completed successfully. No emulator or physical-device runtime test was available in this sandbox.

## Scope

This release adds the request-scoped PonyX return-leg controller, accessibility-tree actions, bounds-tap fallback, optional Android 30+ screenshot resolver handoff, exact-file FileObserver monitoring, post-action file verification, and live-service rebinding for existing Autopilot stages.
