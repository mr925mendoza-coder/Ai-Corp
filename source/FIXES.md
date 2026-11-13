# Ai Corp — Fixed Reference Sources: What Was Fixed

Every defect from Merlin's reviews of the two drafts (Gemini capture skeleton;
Gemini PersonaSettingsScreen), mapped to the file(s) changed and the fix.
Project layout: standard Android module — sources live under
`app/src/main/java/com/aicorp/studio/…`.

## Defect table

| # | Defect | File(s) | Fix |
|---|--------|---------|-----|
| 1 | `HandoffIntentUtils.buildShareBody` declared `: Int`, returned a String | `capture/handoff/HandoffIntentUtils.kt` | Signature corrected to `: String`; body builder extracted. |
| 2 | `HandoffEntity` defined twice | `capture/db/HandoffEntity.kt` | Defined exactly once; the duplicate (in the draft's MainActivity section) is gone. |
| 3 | `processCapturedPayload` never parsed; `CaptureState.ProcessingInput` unused | `capture/handoff/HandoffViewModel.kt`, `capture/handoff/HandoffIntentParser.kt`, `capture/handoff/HandoffModels.kt` | ViewModel sets `ProcessingInput`, runs the payload through `HandoffIntentParser`, then `ReadyForReview(parsed envelope)`. Unparseable payload → explicit `CaptureError` state (never silent); envelope task-id must match the pending task or the capture is refused with an error. |
| 4 | Diff engine asserted, not implemented | `capture/diff/DiffEngine.kt`, `capture/diff/DiffModels.kt` | Real LCS-based line differ producing ordered CONSISTENT/DELETED/ADDED `DiffLine` lists, plus add/delete counts; LCS table size guard (4M cells) falls back to remove-all/add-all instead of blowing up on huge files. |
| 5 | Roster drift: dispatch enum lacked ChatGPT; prose dispatched to Claude | `capture/handoff/HandoffModels.kt`, `capture/router/AgentProfileRouter.kt`, `capture/ui/OutboundDispatchCard.kt`, `capture/ui/CaptureResponseBottomSheet.kt`, `capture/pipeline/PipelineSequencer.kt` | `ExternalAgent` = CHATGPT / GEMINI / MUSE / MANUS. Claude appears only as `TaskKind.SIFT` — the conditional, credit-gated sift step (Spec §2.11) — never a dispatch target or persona. |
| 6 | Pending-handoff state lived in ViewModel memory | `capture/handoff/PendingHandoffStore.kt` (new), `capture/handoff/HandoffViewModel.kt`, `capture/db/HandoffRepository.kt`, `capture/db/HandoffDao.kt` | Pending state goes through the `PendingHandoffStore` interface (file-backed reference impl; production binds to `current_state.json`, the single state authority). Room kept strictly as audit history — the draft DAO's `getLatestPendingHandoff` was deleted as Room-as-state. |
| 7 | Dashboard rendered a hardcoded sample task list | `capture/ui/PipelineDashboardScreen.kt` | Screen takes the actual task list as a parameter and renders it; progress is computed from it; empty state tells the user how tasks appear. No sample data anywhere. |
| 8 | `advanceToNextTask` marked COMPLETED unconditionally | `capture/pipeline/PipelineSequencer.kt` | Guarded state machine: advance only from IN_PROGRESS, marks AWAITING_REVIEW when a next task exists; FAILED is terminal (cannot advance to completed); past-the-end returns null safely and parks the index at `size`. `failCurrentTask()` makes failure explicit, and failures are never dressed as success. |
| 9 | Placeholder package `com.studio.multiagent` | all sources | Everything re-homed under `com.aicorp.studio.*` (root, `.core`, `.capture.*`, `.settings`); package declarations and imports verified consistent. |
| 10 | Settings UI invented its own PersonaConfig with a raw-key field and an EncryptedSharedPreferences manager | `settings/PersonaSettingsScreen.kt` | Rebuilt on AiMasterCore types only: the core's `PersonaConfig` (credentialId reference, no key field) and `CredentialStore`. No EncryptedSharedPreferences anywhere. Screen and core reference the same types. |
| 11 | Key fields prefilled with stored secrets; saves per keystroke | `settings/PersonaSettingsScreen.kt`, `settings/CredentialCatalog.kt` (new) | Key cards show PRESENCE only (SET/MISSING + label) from the store's shared-credential state. Entering a key opens a dialog whose field starts empty; the secret is written to the store exactly once, on confirm. Remove is explicit with a confirmation dialog. Persona editor edits name/prompt/provider/model/credentialId (choices = stored metas for that provider, or "inherit shared") — no raw-key field. Provider/model changes run through `PersonaSwitcher.switchProvider`: unusable target → old config kept, reason shown in the dialog. |
| 12 | Persona list hardcoded in the composable; stale cast (RED EYE personas, stale model names) | `settings/PersonaRepository.kt` (new), `settings/PersonaSettingsScreen.kt` | Personas come from `PersonaRepository`. Seeds are Ai Corp's stations — ChatGPT coordinator, Gemini builder, Muse refiner — with model strings clearly marked as samples ("… (sample — set your model)"). Manus renders as a static lane card: "courier lane — no persona, no key", not editable. No Ethyl Red / RED EYE cast anywhere. |

## Pinned versions (project skeleton — scope addition)

Chosen as a coherent set of documented stable releases (Google/AndroidX
release pages, Google's Tink setup documentation). They exist together on
paper; they have NOT been resolved by a real Gradle run here.

| Piece | Version |
|---|---|
| Gradle (wrapper) | 8.14.3 |
| Android Gradle Plugin | 8.13.2 |
| Kotlin | 2.2.20 |
| KSP (Room compiler) | 2.2.20-2.0.3 |
| Compose BOM | 2025.08.01 |
| activity-compose | 1.11.0 · core-ktx 1.17.0 |
| Lifecycle (viewmodel-ktx / viewmodel-compose) | 2.9.3 |
| datastore-preferences | 1.1.7 |
| Room (runtime / ktx / compiler) | 2.8.3 |
| tink-android | 1.20.0 |
| kotlinx-serialization-json | 1.9.0 |
| kotlinx-coroutines-android | 1.10.2 |
| compileSdk / targetSdk / minSdk | 36 / 36 / 26 |
| Java / Kotlin target | 17 |

Tink note: the core draft's AEAD lookup used the pre-1.15 form
`getPrimitive(Aead::class.java)`. Per the pinned tink-android 1.20.0 API the
call in `core/AiMasterCore.kt` is now
`getPrimitive(RegistryConfiguration.get(), Aead::class.java)` (import added).
Semantics unchanged. The manifest declares INTERNET only:
`REQUEST_INSTALL_PACKAGES` belongs to the separate APK-install lane
(Spec §8) and is deliberately not declared yet. The Gradle wrapper JAR/scripts
are not included — only `gradle-wrapper.properties`; run `gradle wrapper`
once during builder setup.

## Decisions Merlin should double-check

1. **Provider.META added to the core enum.** The approved core shipped
   GEMINI / OPENAI / ANTHROPIC only, but Ai Corp's refiner is Muse (a Meta
   model) and the roster law requires a Muse persona. `META("meta")` was
   added; existing entries and all semantics untouched. If the core is to stay
   byte-frozen, the alternative is representing Muse's persona under an
   existing provider, which would be dishonest — flagged rather than hidden.
2. **Global key cards iterate the full core Provider enum** (including
   ANTHROPIC — Claude's provider, relevant only to the conditional sifter's
   API lane if one is ever used). This follows the core as written.
3. **CredentialCatalog is a new supporting type.** The core `CredentialStore`
   exposes no enumeration, so settings keeps its own metadata registry of the
   credentials it creates. Secrets still live only in the store.
4. **HandoffEntity keeps `agentName` as a plain String** (as in the draft)
   rather than the ExternalAgent enum — Room has no converter in this slice.
5. **PendingHandoffStore production binding** is to `current_state.json`
   (documented in the file); the shipped reference implementation uses its own
   `pending_handoff.json` so the slice is self-contained.
6. **Compose API surface** (e.g. `ModalBottomSheet`, `ExposedDropdownMenuBox`
   `menuAnchor()`) targets the pinned BOM's Material3; minor signature drift
   across Material3 point releases is possible and was not compiler-checked.

## NOT VERIFIED

No compilation, lint, or run was performed — there is no Android SDK or
Gradle in this environment. These sources were written for internal
consistency (matching types, imports, and package paths, verified by
inspection) against the pinned versions above. The first real build belongs
to the builder, and any compile error found there comes back through the
handoff loop like any other returned work.
