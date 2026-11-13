# AI CORP — Settings Reframe Update

## Applied change

Applied the supplied single-file `PersonaSettingsScreen.kt` update over the current import-fix and camera source tree. Settings now opens with **Lanes — How Work Travels**: ChatGPT, Gemini, and Muse app-lane cards first; the Manus courier lane and conditional sift rule appear in that section. API credentials are demoted to **Optional Accelerators — API Keys (Not Required)**. Neutral “ON FILE” / “NOT ADDED” labels replace the misleading missing-key alarm, and persona/key dialogs explain that API keys are optional.

Per the supplied fix note, only Settings screen content and framing changed. Credential encryption, presence-only handling, key entry/replace/remove behavior, persona repository/editing, and PersonaSwitcher behavior were left intact.

## Verification

`assembleDebug`, `testDebugUnitTest`, and `lintDebug` all completed successfully. The existing five local unit tests passed. The APK is debug-signed; no physical Android device/emulator or agent-to-agent app automation was tested in this build.

## Important scope clarification

This update accurately reframes the product around an app-lane sneaker-net and removes the false implication that users must set up API keys before work can flow. It does **not** implement additional automation. Dispatch still uses Android's share chooser and a user selects/returns through installed apps; automatic app launch, unattended transfer/return, task scheduling, multi-stage agent orchestration, and the conditional Sift engine remain future work. The Settings copy should not be taken as evidence those automation mechanisms are already present.
