# AI CORP v3 — Delivery Notes

## Implemented in this source package

- SAF workspace selection with persisted tree URI and governance folders: `current_state.json`, `tasks/`, `inbox/`, `outbox/`, `handoffs/`, `approvals/`, `audit/`, `releases/`, and `src/`.
- `current_state.json` is the live pipeline authority; Room remains audit/history only. State writes use a temporary file and replacement.
- Existing private `project/` and `finished-products/` content is not silently discarded. An explicit import action copies it into the selected workspace's `src/` and `releases/` trees.
- Four floodgate state records and audit events, with self-advancing automation policy and automatic rework representation.
- Claude is represented as a conditional sift attempt, not a persona or dispatch target; a no-return attempt is represented as the Gemini → Muse fallback route.
- Persistent persona metadata in `personas.json`; secrets remain in the existing encrypted credential store and are never displayed.
- Known app-lane routing for ChatGPT/Gemini with truthful Android share-chooser fallback; inbound text/image `SEND` and `VIEW` declarations.
- Android TextToSpeech read-back path for returned photo/image context.
- Live dashboard workspace/stage/floodgate card and plain-language `WALKTHROUGH.md`.
- Existing locked AI CORP mark and high-tech interface assets retained.

## Verification evidence

`build-evidence/v3-final-build-test-lint.log` records the attempted full command:

```text
./gradlew clean testDebugUnitTest lintDebug assembleDebug --no-daemon
```

The source reached Android resource processing, but this ARM64 sandbox cannot execute the x86-64 AAPT2 binary supplied by the Android Gradle Plugin/SDK. The final failure is:

```text
AAPT2 ... ELF 64-bit LSB pie executable, x86-64
Syntax error ...
AAPT2 daemon startup failed
```

Java/JDK and Android SDK setup were otherwise completed. No source-level Kotlin error was reported before AAPT2 resource processing.

## APK status

The included `AI_CORP-v3-debug.apk` is the original supplied sift-finished debug APK retained as a baseline reference because this ARM64 build host could not produce a new APK. It must not be represented as a v3 rebuild. Rebuild the included source on an x86-64 Android build host (or an ARM host with a native AAPT2 toolchain), then replace that baseline APK with the resulting `app/build/outputs/apk/debug/app-debug.apk`.

The source package is the authoritative v3 deliverable. This limitation is disclosed rather than claiming a binary that was not built from the v3 source.
