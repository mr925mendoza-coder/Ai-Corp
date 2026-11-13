# AI CORP — IMPORT FIX (drop-in over the round-2 tree)

Written by Merlin against the round-2 source tree (the exact tree the
round-2 APK was built from). Six files, same paths — unzip over the
round-2 project and rebuild. Nothing else changes: pins, package,
manifest, branding all untouched.

## What this fixes (the commander's field report, in his sequence)

1. **The import rejected real returns.** The parser ran one strict decode;
   Gemini's Task #547 return — a proper json-handoff block in a slightly
   different shape (`targetId` instead of `target`, `filesModified` at the
   top level, no `payload` wrapper) — died with the same "No handoff
   envelope found" as no return at all.
   → The parser now decodes strictly first, then runs a tolerant normalize
   pass that forgives the known shape differences (aliases, flat layout,
   missing optional fields, language guessed from file extension). Task
   #547's envelope shape is the case this was built against: it now
   imports as NORMALIZED and reaches review, flagged.
2. **Judgment moved from the door to the review.** A return with no
   envelope at all is no longer rejected: it is filed RAW and flagged
   UNVALIDATED at the review screen — raw reply visible, approve applies
   no files (it only clears the handoff), discard throws it away. The
   commander judges returns where he can see them.
3. **The trap is dead.** In round 2 a stuck handoff could only be cleared
   by approving/discarding a review the return could never reach; the
   capture sheet re-appeared on every launch and the only escape was
   uninstalling the app. Now:
   - "Discard this handoff" buttons live on the capture sheet AND the
     error screen — one tap clears the pending handoff, dashboard back.
   - The capture sheet no longer hijacks launches: the awaiting state
     lives on the dashboard queue card; tapping the card opens capture.
     The sheet still opens on its own when a return is actually being
     processed or is ready for review.

## Files (drop over the round-2 tree at these paths)

- `project/app/src/main/java/com/aicorp/studio/capture/handoff/HandoffIntentParser.kt` — strict + tolerant parse, ParseOutcome
- `project/app/src/main/java/com/aicorp/studio/capture/handoff/HandoffModels.kt` — forgiving defaults; ReadyForReview carries a validation note
- `project/app/src/main/java/com/aicorp/studio/capture/handoff/HandoffViewModel.kt` — accept-and-flag filing, abandonPendingHandoff(), sheet-request flow
- `project/app/src/main/java/com/aicorp/studio/capture/ui/CaptureResponseBottomSheet.kt` — sheet opens on purpose, discard buttons, IMPORT NOTE banner at review
- `project/app/src/main/java/com/aicorp/studio/capture/ui/AiCorpDashboard.kt` — queue card is tappable, opens capture
- `project/app/src/main/java/com/aicorp/studio/MainActivity.kt` — one line: queue tap wired to the capture sheet

## Honest limits

- Written and line-reviewed by Merlin against the round-2 tree.
  **Not compiled by Merlin** — no Android SDK on his machine. The
  builder's build is the compile check, as with the foundation.
- Existing tests should still pass: valid envelope parses, garbage and
  missing payloads still return null from `extractEnvelopeFromText`.
  Suggested new regression test: Gemini's flat-shape envelope (Task
  #547) must parse as NORMALIZED, not null.
- NOT in this patch (round-3 scope): the stations-as-connections engine,
  SAF workspace / current_state.json, settings persistence, camera.
