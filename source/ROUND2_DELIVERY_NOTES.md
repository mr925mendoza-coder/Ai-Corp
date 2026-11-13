# AI CORP — Round 2 Delivery Notes

## Round 2 changes completed

- **D4 assignment text input:** the reachable dispatch sheet now includes title and instruction fields; Dispatch stays disabled until both are populated, and entered text is passed into the handoff envelope.
- **D5 voice doors:** the dispatch sheet now offers platform speech recognition to append spoken instructions and Android TextToSpeech readback of the entered instruction.
- **D1 Settings reachability:** a Settings icon in the home header opens the existing persona/credential UI and returns home. It uses the existing Keystore-backed encrypted credential store. The metadata catalog and persona repository used by this route are in-memory, so those UI metadata/persona edits do not survive process restarts; provider credentials themselves use the existing encrypted store.
- **D2 pipeline navigation:** the pipeline remains presented on the home screen (folded into Home rather than adding a separate route).
- **D3 conditional sift label:** corrected to “Claude if credits are available · otherwise Gemini + Muse.” This is an accurate label only; the conditional sift engine is not implemented.
- **Queue readout:** the home queue now reflects the current outstanding handoff exposed by the existing capture ViewModel and shows a truthful empty state otherwise.
- Added JUnit tests for file-backed pending handoff save/reload/clear and valid/malformed/missing handoff-envelope parsing.
- Existing pinned Gradle, Android plugin, Kotlin, Compose and runtime dependency versions and application ID remain unchanged. Added JUnit 4.13.2 as a test-only dependency.

## Verification

- `:app:assembleDebug`: **BUILD SUCCESSFUL**.
- `:app:testDebugUnitTest`: **3 tests, 0 failures, 0 errors**.
- `:app:lintDebug`: **BUILD SUCCESSFUL**.
- Full combined output: `build-evidence/round2-final-build-test-lint.log`.
- APK credential-pattern scan included. Broad `sk-` search reports one match in `classes10.dex`; inspection of the exact bytes shows it is the compiler-generated R8 identifier `&$r8$lambda$dGO8jpryYIoT6ER8sk-8II6BpFs`, not a key/token. No `AIza`, `EAA`, `AKIA`, or PEM private-key pattern was found. No provider credential is configured or embedded by this implementation. The broad string scan is disclosed rather than represented as a clean no-match result; this pattern scan does not prove absence of every possible secret.
- APK is debug-signed; this is not a release/Play Store signing artifact.

## V3 increment implemented

- Added `WorkspaceManager` with persisted SAF tree URI, governance directories, atomic `current_state.json`, private fallback, explicit private-content import helper, and live dashboard stage/floodgate/location card.
- Pending handoff authority now lives in `current_state.json`; Room remains audit-only. Existing store API and unit-test constructor remain available.
- Added serializable pipeline/floodgate models and a deterministic self-advancing Claude-if-returned, otherwise Gemini-then-Muse sift policy. Claude remains a conditional step, never a persona or dispatch target.
- Persona settings now use a JSON-backed repository that initializes defaults only once and survives process restart.
- Added known-package app-lane routing with truthful chooser fallback plus inbound `VIEW` and image `SEND` declarations.
- Added `WALKTHROUGH.md` with disclosures and evidence placeholders.

## Remaining / not implemented in Round 2 (explicit)

The Round 2 brief contains much larger requirements beyond the reachable Round 1 defects. These remain unfinished and are not claimed as working:

1. **Device evidence:** no device/emulator run or screen recording of folder selection or an engine-carried dispatch/return/validation/queue-advance trip was available.
2. **Live dashboard state:** lane chips and station cards are still mostly informational; complete lane registry/key-derived states, task queue, station history, and release files from the real workspace are not wired. Only the outstanding handoff state is now reflected in the queue summary.
3. **Complete automation engine:** no supported AI-app deep-link/app-open routing, cross-app assisted automation, workspace/context snapshot packaging, automatic return detection, full validation-to-queue-advance engine, Gemini↔Muse pass-counting loop, executing conditional sift, or Manus release export pipeline. Current dispatch still uses Android's share chooser/manual courier.
4. **Provider return automation:** external apps and provider APIs are intentionally not invoked; Android share/chooser remains the only boundary.
5. **Device evidence:** no device/emulator run or screen recording of an engine-carried dispatch/return/validation/queue-advance trip was available. Speech recognizer and TTS are wired to Android platform interfaces, but were not exercised on a phone in this sandbox.
6. **Settings metadata persistence:** credential key material is handled by the existing encrypted store, but credential metadata catalog and persona list remain in-memory implementations.

Therefore this is a Round 2 increment addressing text/voice inputs, Settings access, Sift wording, and basic queue visibility—not completion of the Round 2 full automation/camera/workspace scope. No claim is made that those unimplemented requirements are finished.
