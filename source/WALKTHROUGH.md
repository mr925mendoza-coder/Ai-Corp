# AI CORP Studio walkthrough

## First launch and workspace

The app starts with a private app workspace. Open **Choose folder** on the dashboard and select a folder with Android's system folder picker. The app creates `tasks`, `inbox`, `outbox`, `handoffs`, `approvals`, `audit`, `releases`, and `src`. The selected tree URI is persisted by Android; `current_state.json` is the live authority and includes the Sift route/completion lock.

Existing private `project` and `finished-products` content is not deleted. The workspace manager exposes an explicit import operation for copying it into `src` and `releases`; it is never silently discarded.

## Corrected pipeline river

The dashboard draws and exposes real dispatch cards in this order: **Gemini — Intake**, **Gemini — Intake Framing / Brief**, **ChatGPT — Architect**, **Gemini ⇄ Muse — Mill**, **Sift Floodgate 2**, **Muse — Check**, **Manus — Builder**, then **Finished Product Floodgate 4 / shelf**. Every card launches the real `OutboundDispatchCard`; the framing card is an additional distinct Gemini task before ChatGPT. Station cards without files open the assignment composer so the user can provide the idea/instruction; they are not informational-only controls.

Floodgate 3 is represented by the pre-build Muse Check and Floodgate 4 by post-build validation and the finished-product shelf. A failed check records automatic rework state/audit; no stage requires a manual stage gate. Return capture still offers accept/discard for file safety.

## Sift route and OS boundary

Sift presents three real dispatch actions whenever no Sift handoff is already open and Sift is not completed/locked: **Dispatch real Claude Sift attempt**, **Dispatch real Gemini Sift action**, and **Dispatch real Muse Sift action**. The user may choose Gemini or Muse directly; Claude remains available as the conditional route. Claude dispatch persists `claude_attempted`; a returned Claude report completes Sift exactly once and locks fallback out. If Claude closes without a return, recording that OS boundary enables Gemini. A returned Gemini report exposes Muse, and a returned Muse report completes Sift exactly once.

Selection is never gated on whether a source snapshot exists. When no snapshot is available, the selected action still dispatches through Android's chooser with no files and explicit instructions to state that the source snapshot is absent. A pending handoff disables duplicate dispatch, and completion locks every fallback/action route. The app does not claim a provider API connection; Android share/chooser is the transport boundary.

## Handoffs and evidence

Outbound work is packaged as a machine-readable envelope. Known ChatGPT and Gemini package targets are attempted only when installed; otherwise the standard Android chooser opens. Returned `SEND`/`VIEW` content is matched to the outstanding task before file-safe return handling. Device/emulator provider evidence is not available in this sandbox; build/test/lint output is recorded after toolchain verification.
