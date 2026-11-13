# AI CORP Round 3 Correction v5 delivery notes

## 1. Correct river and real station actions

**Built:** Dashboard order and labels now show **Gemini — Intake**, the additional distinct **Gemini — Intake Framing / Brief**, **ChatGPT — Architect**, Gemini/Muse Mill, Sift Floodgate 2, Muse — Check, Manus — Builder, and Floodgate 4 / finished-product shelf. The framing task has unique id `intake-brief` and appears before `architect` in `correctedPipelineTasks()`. All station cards dispatch through `OutboundDispatchCard`; file-less stations use the assignment composer.

**Not built:** No provider API or unattended external-app automation; Android chooser remains the truthful transport boundary.

## 2. Sift route and persisted state

**Built:** Sift now offers three real actions—Claude, Gemini, and Muse—without gating selection on `hasSourceFiles` or an exact preselected route state. Buttons are disabled only while another handoff is pending or after Sift completion/lockout. Claude dispatch records `claude_attempted`; Claude completion locks fallback; Claude closure enables Gemini; Gemini return exposes Muse; Muse completion locks the route. Direct Gemini and Muse selection remains available as an explicit user choice, while pending state prevents duplicate dispatch.

When no source snapshot exists, the selected action still creates a real outbound task envelope with no files and clear instructions that the snapshot is absent. Sift copy uses dispatch/action language and contains no review-and-approve, commander-approval, referee, or placeholder flow.

**Not built:** The app cannot prove whether a provider is installed or whether a user closed another app, so closure is an explicit OS-boundary action.

## 3. Floodgates 3 and 4

**Built:** Muse — Check is represented as the pre-build check station; Floodgate 4 / shelf is represented as post-build validation with automatic rework wording/state and audit-capable floodgate models.

**Not built:** No device-side build/package validator was available in this sandbox.

## 4. Verification and documentation

**Built:** Walkthrough and this note describe the corrected river, the additional Gemini framing station, direct Sift choices, no-source dispatch behavior, and completion/pending safety. Pipeline order test coverage now verifies the nine-task sequence and the unique `intake-brief` id.

**Verification:** `grep` was run for obsolete Sift blocking/approval copy. Remaining matches are unrelated generic configuration/comments (for example, TODO placeholder wording in persona configuration and legacy commander language outside Sift); no Sift dead-end source blocker or approval/referee action copy remains.

**Build caveat:** `./gradlew testDebugUnitTest lintDebug assembleDebug` was run from the project. It stopped before compilation because this sandbox has no configured Android SDK: `SDK location not found. Define a valid SDK location with an ANDROID_HOME environment variable or by setting the sdk.dir path .../local.properties`. Earlier baseline evidence also recorded the ARM64/x86-64 AAPT2 incompatibility after resource processing; neither issue is a source-level test failure.
