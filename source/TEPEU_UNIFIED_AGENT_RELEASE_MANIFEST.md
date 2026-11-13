# Release Manifest — AI Corp v0.7.0 Unified Tepeu

## APK identity

| Field | Value |
|---|---|
| Application ID | `com.aicorp.studio` |
| Version name | `0.7.0-tepeu-unified-agent` |
| Version code | `7` |
| Build variant | `debug` |
| APK file | `AI-Corp-v0.7.0-Tepeu-Unified-Agent-debug.apk` |
| APK size | `23,776,190` bytes |
| APK SHA-256 | `4393bbb2b2d96b00f50ed323f21e786d5c839ce241b967d1125293f373999736` |
| Debug certificate SHA-256 | `9d63f1f3c7d26169576543a6b3064c870e370ff5aebc91c94360983bafd9798e` |

The certificate digest matches the prior `AI-Corp-v0.6.0-Tepeu-Dispatch-SuperViz-Photos-debug.apk`, so this debug build is signature-compatible with that delivered APK.

## Verification

- Command: `bash ./gradlew --no-daemon testDebugUnitTest lintDebug assembleDebug`
- Result: `BUILD SUCCESSFUL`
- Unit tests: 21 total; 0 failures; 0 errors; 0 skipped
- Android lint: successful; 24 warnings and 1 hint reported
- APK package, version, and signature verified with Android build tools
- Build log included in the update ZIP as `release/BUILD_VERIFICATION.log`
- No physical-device installation or runtime test was available in the build environment

## Scope

The update unifies Tepeu chat, camera vision, courier, and existing Autopilot controls; persists bounded local Tepeu conversation/task context; links mission IDs to dispatch and reviewed returns; adds only a labeled-node accessibility bounds-tap fallback with post-action verification; and updates the related UI/settings disclosures. See `TEPEU_UNIFIED_AGENT_UPDATE.md` for behavior and limitations.

No screenshot-based coordinate fallback was added. Existing file-safety prompts, user-controlled runtime camera/microphone permissions, and the Android Accessibility enablement gate remain in effect.
