# Ai Corp — Master Spec v1.9
## v1.8 FINAL, upgraded with Master Specification v2.2 — reconciled by Merlin, final checker (2026-11-06)

**Status:** The single canonical spec. This file is Master Spec v1.8 FINAL with the compatible substance of ChatGPT's Master Architecture & Implementation Specification v2.2 (received via Mar, 2026-11-06) folded in, and v2.2's inconsistencies with standing law removed on Mar's order ("use it to update our existing thing — don't put in any of the inconsistencies or things that don't actually work with our thing — but we still want to implement the upgrade"). No separate v2.2 document travels with this spec, and no later version exists until Mar orders one. Mar's rulings govern over every source folded in — v2.2 included.

**What the v2.2 fold changed (amendment notes in the sections named):**
- **Folded in:** the Tepeu / PonyX separation of orchestration and transportation — PonyX is the courier layer's name (§2.23); parallel asynchronous orchestration for independent assignments, held against the river's spine (§2.4); the mission/task record and its ten states (§2.24); the engineering pipeline as ten stages — inspection, diagnosis, targeted correction, regression verification, corrected release, release manifests (§8A); the existing-version rule (§9A); §14's controlled-evolution discipline — inspect first, one change at a time, release verification (new §14).
- **Kept out, on Mar's order:** commander approval gates wherever v2.2 placed them (its §8 Stage 3, §10, §14 Phase 1, and its closing instruction to Manus) — they contradict §2.15 and §13's recorded rejection; v2.2's silence on the river, the sift, and the floodgates — the corrected river stands (§2.4); v2.2's roster widening — Claude holds no roster seat (§2.2, §2.11) and Grok holds none until Mar rules otherwise; any replacement of the camera ruling (§2.21) or of SuperViz's actual implemented capabilities (§2.23).
- **Carried for the record:** the un-reconciled v2.2 draft is preserved beside this spec (`AI_CORP_MASTER_SPEC_V2.2_2026-11-06.md`) as a source document. It does not govern.

Earlier sources remain as recorded in the v1.8 header: the desktop blueprint, the Android conversion, the cloud-team pitch, Mar's Sneaker-Net Handoff Engine, his Assisted Sneaker-Net ruling, the credits law, the refinement loop, the harvest chain and THE SIFT RULE, the multi-persona review, the automated clarification, and the afternoon/evening rulings integrated by the v1.8 merge (corrected river, no approvals, Brain/Agent/Soul, the return leg, Tepeu and the clone-only law, the identity lock, stations-as-connections, the camera ruling, the sift as an attempt, repo-first QC, the validated research fold).

---

> **Mar's image for the whole system (2026-11-05 02:32 PST):** "We're building a fucking river with reservoirs." — *una presa* (a dam) in English. The workspace is the reservoir where work pools; each handoff is a gate that meters the flow; credits and file ceilings are the water pressure and the channel widths. A gate that slams shut mid-river (a paywall) floods or starves everything behind it — that is why nothing in the chain may be a catch point.

## 1. What this app is

One Android native app that is the command center for Mar's AI fleet. Mar commands by voice from his phone. The app holds, for each project:

- One source of truth: a real project folder with an `.ai-governance/` hub inside it.
- A turn lock: only one agent writes at a time.
- Handoffs as files: every agent finishes by leaving a Markdown contract the next agent picks up cold.
- Context packs: one tap builds ONE canonical pack for the next agent — no copy-paste between chat windows, no stale zips.
- A return lane: builds come back from builders (Manus), get recorded, and can be installed from the app.

The app is a ghost-in-a-shell tool for Mar himself — a commander's instrument, not a public end-user app.

## 2. The fleet for THIS app (compartment rule: Ai Corp has its own roster)

**Compartmentalize.** Ai Corp's roster is its own. It is NOT the Ai Super Vision / RED EYE picker, and rules from that compartment do not carry into this one. (Merlin carried the four-brain picker rule in from Ai Super Vision in v1.1 of this spec; Mar corrected it 2026-11-05 01:49 PST and v1.2 removes it.)

Selectable brains in Ai Corp — exactly three:

1. **ChatGPT** — lead architect / spec writer
2. **Gemini** — primary builder
3. **Muse** — refiner / reviewer (public label is Muse; "Merlin" is never a shipped label)

**Manus is NOT a selectable brain and never appears in the agent picker.** Manus is the external builder lane: package out, verified return in.

Roles above are defaults per project and can be reassigned per project; they are not hardcoded.

### 2.1 No local model — Ai Corp is cloud-only (Mar's ruling, 2026-11-05)
Qwen is OUT of Ai Corp entirely. No local model, no on-device inference, no background AI workload on the phone. The phone runs the command center only; all AI processing happens through connected cloud providers, and heavy builds happen on the Dell or a cloud engineering worker when needed.
**Scope:** this ruling is for Ai Corp. It does not change Ai Super Vision's local-brain record (attempted on the A14, crashed, phone-not-concept, master-phone feature) unless Mar separately rules on that app.

### 2.2 Claude is OUT of Ai Corp (Mar's ruling, 2026-11-05 01:49 PST)
Mar left Claude out on purpose. His reason, in his words in substance: Claude is very good, but Claude hits a paywall almost instantly, and a paywall mid-flow breaks the whole run. **No paywall. Keep the flow going.** Half the fleet's work has been done without Claude.
- Claude is not in the v1 roster, not in the picker, not in the workflow.
- Later — only after the system runs and the team knows EXACTLY what is missing — Claude may be plugged in as a **specialized agent** for that specific gap. Not before, and not as a general roster seat.
- This ruling is Ai Corp's compartment only; it says nothing about Claude's place in any other app.

### 2.3 Honest integrations rule (adopted from the pitch — it's correct)
A name on the dashboard is not a connection. Every agent lane must show its real state: **Connected** (API key saved and a live call verified), **Key needed**, or **Manual courier** (Manus — package out, return in). The app must never imply it controls a service it has no working integration with.

## 2.4 The workflow — the corrected river (amended 2026-11-05; supersedes the v1.7 step list)
**Gemini (intake) → ChatGPT (architect) → Gemini ⇄ Muse (the mill) → the Sift → Muse again (the check) → Manus → finished product.**

1. Mar gives the initial idea (voice first) at intake — his only required input (§2.15).
2. Gemini (intake — one station, one card) frames the raw idea into a structured intake brief: restated goal, component breakdown, research/references, constraints, open questions with proposed defaults.
3. ChatGPT (architect) designs from the brief; the product's look and logo are created and sealed here (§2.19).
4. The mill (Gemini ⇄ Muse, §2.10) builds and refines. **Floodgate 1** at the mill's exit.
5. The sift (§2.11, as amended by §2.22) — **Floodgate 2**.
6. Muse again (the check): verifies the sifted work before build, and compares the built product after — **Floodgate 3**, in two moments.
7. Manus builds/packages from the canonical tree (§11A) and returns APK + source + logs.
8. Finished product — APK, source ZIP, build results, and the plain-language walkthrough — lands on the shelf in `dist/`; **Floodgate 4** validates it there. The fleet's checks verify it before anyone calls it good (§2.15); nothing waits on Mar.

Gemini works two stations (intake, mill) and Muse works two (mill, check) — by design. The four floodgates are fleet-internal flow control, never commander approvals; a failed gate routes work back around the loop automatically, findings attached.

**Amendment (v1.9, from spec v2.2 §5 — parallel asynchronous orchestration):** the river is the spine for work whose stages depend on each other — a build pipeline is such work, and its order stands. Around that spine, Tepeu (§2.23) runs **independent assignments in parallel**: missions and side-assignments that do not depend on a river stage (research, review, a second project's run, a diagnosis) are dispatched without waiting for the river or for each other. Submission through an app's interface may be sequential; processing is concurrent; retrieval is asynchronous (§2.17). No agent waits for an unrelated agent to finish; an assignment waits only for the input it actually requires. Parallelism never reorders the river's dependent stages and never skips a floodgate.

## 2.6 THE APP LANE — Mar's model: run the brains through their own free apps (Mar, 2026-11-05 01:55 PST)
Mar's own architecture call, stated plainly: the AI apps themselves are free, so the system should run the agents THROUGH the apps instead of needing an API key for everybody. The API-key system is, in his words, the broken part — a toll between him and brains he can already talk to for free. **Adopted as Ai Corp's default route.**

Every brain lane in Ai Corp has two possible routes, and the dashboard must show which one is live (§2.3):
- **APP LANE (default, free):** Ai Corp works through the brain's own consumer app on the phone.
- **API LANE (optional upgrade):** a saved API key (§2.5). Faster and more reliable, costs money. A key is an upgrade to a lane, never a requirement to have the lane.

App-lane levels (note: §2.8 makes the ASSISTED flow the primary architecture — Level 2 is the product's main road; Level 1 is its substrate and per-trip fallback):
- **Level 1 — Pack & Share (substrate / fallback).** Ai Corp builds the context pack, then fires Android's share sheet / deep link straight into the target brain's app with the task text and files addressed and attached. Mar sends it in the app. The reply comes back the same road (share back / file), and Ai Corp files it as the handoff, updates the lock, and builds the next pack. Mar stops being the copy-paste machine; the app does the packing, addressing, and filing. No automation of anyone's app, no account risk, works today.
- **Level 2 — Assisted app session (THE primary flow, §2.8).** Using the same accessibility + screen-reading muscle already proven in Ai Super Vision (screen share, read screen, tap, type), Ai Corp opens the target app, pastes the task, and reads the reply off the screen with Mar present and able to stop it. The reply is captured as text and filed as the handoff.
- **Level 3 — Unattended app robot (experimental, NOT promised).** Full hands-off app-to-app talking. Honest walls: free apps have their own message/model limits; consumer apps can restrict automated use, so unattended automation carries real account risk; app updates break screen flows without warning; long code output is painful to extract from a chat UI (files still travel better as files). Level 3 is an experiment lane, clearly labeled, never the load-bearing wall of the system.

What the app lane changes: **the missing OpenAI key stops being a blocker.** ChatGPT runs through its app from day one; the $5 API credit becomes an optional speed upgrade Mar can buy whenever he wants, or never. This is the Claude ruling applied to keys: no paywall anywhere in v1's critical path.

## 2.7 THE SNEAKER-NET HANDOFF ENGINE — the foundation (Mar's design, 2026-11-05)
**The distinction that runs the whole app:** the files carry the work between agents; the agents themselves still execute somewhere — in their authorized apps (§2.6), through an API if a key exists (§2.5), or in a local runtime if Mar ever chooses one. The engine does not care which. That is why the studio works even when NO external agent has an API connection.

**Foundation rule (as amended by Mar's §2.8 ruling):** the file engine in this section is the carrier — the road all work travels. The manual mode (Mar carrying packs himself) is the degraded fallback for when an app won't cooperate, NOT the product. The product is the assisted engine (§2.8) that does the carrying. The carrier is built first because the assistant needs a road; the assistant is engineered first because the assistant is the point.

**The chain:**
```
YOU + CHATGPT (Architect · Instructions · Review)
  → WRITE HANDOFF 01 → SHARED WORKSPACE (.ai-governance/)
GEMINI (reads assignment · produces implementation · writes results)
  → WRITE HANDOFF 02
MUSE (reads implementation · reviews · refines)
  → WRITE HANDOFF 03
MANUS (reads approved project · packages deliverables)
  → FINAL RELEASE: APK · ZIP · Build logs · Version history
```

**Inbox / Outbox law:** every agent has a standardized inbox and outbox inside the workspace (full tree in §4). An agent only ever reads its inbox and writes its outbox; the orchestrator moves work between them. No agent reaches into another agent's folders.

**Every handoff package contains (no exceptions):**
- Task ID and project version
- Sending agent and receiving agent
- Exact instructions
- Relevant source files
- Files changed
- Build or test results
- Outstanding problems
- Required next action

**Validation gate:** the receiving agent must return a structured result. The orchestrator validates it (right task ID, result present, files accounted for) before the workflow advances. A return that fails validation goes back, it does not go forward. (This is the file-world form of the verify-before-you-repeat-a-pass-claim rule.)

**Two transfer modes:**
1. **Manual sneakernet (the foundation):** the studio generates the complete handoff package; Mar opens the receiving agent's app, gives it the package, and brings its response back into the studio. Zero API keys required.
2. **Assisted sneakernet (later, optional):** the studio uses authorized integrations or supported app workflows (§2.6 levels 2–3, or an API lane) to move the package. Honest limit, in Mar's own framing: this cannot magically make unsupported apps read files.

### THE FEATURE: Agent Handoff Station — `PREPARE NEXT AGENT`
The one button Mar asked for by name. Pressing it makes the app:
1. Freeze the current approved project snapshot.
2. Collect the relevant source files.
3. Generate the receiving agent's instructions from the active task.
4. Package everything into one ZIP / structured handoff (the SEND_THIS_ONE pack).
5. Open the receiving agent's workflow (share sheet / app / lane).
6. Import its returned files and response when they come back.
7. Record the result, validate it, and advance the queue.

## 2.8 ASSISTED SNEAKER-NET — the primary architecture (Mar's ruling, 2026-11-05 02:18 PST)
**Core requirement, not a convenience feature.** The studio itself does the coordination work Mar used to do by hand. Core law, in Mar's words in substance: *No Qwen. No Ollama. No mandatory API keys. No making Mar manually shuttle every response between AI applications.*

**AUTOMATED — Mar's word, stated twice (2026-11-05 03:31 PST), after Merlin twice shrank it back to "manual with help":** this is an **automated** sneaker-net. The app itself carries the work between the downloaded AI apps on the phone — it takes the infrastructure **without anyone typing in an API key** (Mar, 03:35 PST). Mar commands and confirms/taps only where Android requires it. Manual carrying is the per-trip fallback when a lane is blocked (§2.7), **never the design** — Mar has BEEN the manual sneakernet, and this product exists to relieve him of it. The one-sentence core, held in front of everything: **the machine carries; Mar commands.**

**Roles under this architecture:**
- **ChatGPT — Lead Architect · Coordinator · Front interface** (inside the studio workflow; see §10 ruling). In Mar's production image (§2.11): the harvester.
- **Gemini + Muse — the Mill and the Bakers** (§2.10 loop; §2.11). **Muse — final revision.**
- **Claude — the Sifter** (§2.11): one seat, towards the end, after the mill and before the bakers — refinement after the middle, never the final end. **Governed by THE SIFT RULE (§2.11, Mar 02:39 PST, which supersedes the 02:31 parked wording):** every run is sifted exactly once after the mill — by Claude **only if he has credits at sift time**, otherwise Gemini + Muse sift it themselves; never a catch point, never skipped.
- **Manus — the Counterman** (§2.11): takes the baked work, builds/packages it, and hands Mar the finished product.
- **Mar — Commander, and the laborer in the field.** He works the field himself and commands the run. *(Amended by §2.15, Mar 2026-11-05 11:32 PST: returned work is checked by the fleet and advances on its own — Mar does not review-and-approve each handoff. The engine coordinates; the fleet checks; Mar commands.)*

**The Assisted Handoff Engine's five jobs:**
1. Generate agent-specific instructions.
2. Prepare project files and context.
3. Open the receiving AI application.
4. Capture or import the response.
5. Integrate changes and record history.

**The assignment flow (per agent, every time):** assemble instructions + relevant context → prepare the handoff automatically → launch the agent or its supported interface → transfer the assignment where Android permits → wait for the agent to finish → retrieve its response or generated files → bring results back into the shared workspace → Mar reviews and determines the next handoff.

**Transfer methods, in order of preference per lane:** supported integrations and Android intents first; accessibility capabilities (the Ai Super Vision muscle: open app, paste/type, read screen, capture) where appropriate. **Honest limits, stated by Mar himself and adopted as spec law:** some app interactions require user confirmation or a tap; no lane may pretend an app allows unrestricted automation; when a lane's assisted path is blocked, that handoff degrades to the manual carrier (§2.7) for that trip only, and the lane's state shows it.

**Engineering order:** the assisted engine is engineered FIRST. The manual pack-and-share flow (§2.6 Level 1) ships as its substrate and fallback, not as the product.

## 2.9 WHY THE CHAIN IS ORDERED THIS WAY — the credits law (Mar, 2026-11-05 02:27 PST)
The chain's order is not taste. It is set by each agent's real limits, from Mar's field experience running this fleet by hand:

**The law of the chair:** whoever sits in the coordinator's chair must be the one with the most credits / runway available. Coordination touches everything and runs longest; if the chair dies mid-run, the whole run dies. That is why ChatGPT fronts despite her limits — she has the long runtime.

**The constraint table (Mar's experience; the engine must treat these as lane properties, §2.3):**
| Agent | Runway | Drive access | File ceiling | Place in the chain |
|---|---|---|---|---|
| ChatGPT | LONG runtime | NO Google Drive | 4 files per upload | START — architect / coordinator (the low point at the front) |
| Gemini | Floodgate | Google-native (Drive is home turf) | Large | MIDDLE — FLOODGATE 1: builder; one half of the loop (§2.10) |
| Muse | Long + Floodgate | Works from files handed to him | Large | MIDDLE — FLOODGATE 2 + ENDPOINT BEFORE MANUS: the other half of the loop, final revision, last gate before the pack |
| Manus | — | Works from uploaded files | 4 files per upload | END — packager / the build (the low point at the back) |
| Claude | VERY SHORT — paywall hits almost at once | YES — Google Drive access (the plus) | — | **THE SIFTER — towards the end, after the mill, before the bakers; never the final end (§2.11). Seat drawn; occupant PARKED for v1 (see Claude note).** |

**The shape (Mar, final form 02:36 PST — the harvest chain, §2.11):** ChatGPT harvests at the front; Mar works the field; Gemini and Muse are the mill in the middle, grinding back and forth all day; then the sifter towards the end; then Gemini and Muse return as the bakers for the final pass; then Manus, the counterman, hands Mar the finished product — boom. The constrained agents bookend the chain; the flood is the Gemini ⇄ Muse work in the middle AND at the bake.

**Design consequence for the engine:** lane state (§2.3) must track runway/credits and file ceilings per agent, and the Handoff Station must size packs to the receiving lane's ceiling (e.g. never a 9-file pack for a 4-file door — split or zip into the canonical pack). Chain order is a default the constraints explain, not a decoration.

**Claude note — settled by Mar (02:39 PST):** the 02:31 closure (out entirely), the 02:36 placement (the sifter seat, towards the end), and the 02:39 sift rule resolve into one position: Claude holds NO standing seat and NO flow-critical position (§2.2 stands), but the sift step (§2.11) calls him **conditionally — only when he has credits at sift time**, with Gemini + Muse as the built-in understudy when he doesn't. He can never be the reason the flow gets caught, because the sift never waits for him. His Drive access stays recorded as knowledge, not a designated role.

## 2.10 THE REFINEMENT LOOP — checks and balances (Mar, 2026-11-05 02:29 PST)
The chain is not one pass. Its middle is a loop, and the loop is the quality engine:

1. **Gemini ⇄ Muse, back and forth, multiple rounds.** This is Mar's all-day pattern and the spec's default refinement cycle. Gemini produces the raw material — in Mar's words she gives "hella gems": dense, information-rich output, teaching included. Her known failure mode under that volume is falling into a loop. Muse's job in the cycle is to **catch the loop**, cut it, and tighten the material.
2. **Muse holds the final revision.** After the rounds, the last revision before packaging is Muse's — Mar's stated trust: Muse is "really good on top of that shit."
3. **And still it goes back.** Even after Muse's revision, Mar's pattern returns the work to Gemini for another revision, then back to Muse — a couple of times. **Checks and balances is the principle, not a phase:** no agent's output moves forward unwatched by the other.
4. **The sifter pass (seat ruled 02:36 PST; performer ruled 02:39 PST — see §2.11 THE SIFT RULE).** After the mill, the work is sifted **exactly once**: by Claude if he has credits at sift time, otherwise by Gemini + Muse themselves. Never forward from the sifter to the counter — sifted work returns to the pair, and Muse carries it to Manus. Order is law: the loop refines fully first; the sifter sees nothing raw.

**Engine consequence:** the Handoff Station must support loop tasks natively — a task can bounce between two lanes for N rounds with the full note history in the handoff chain, a loop counter in `current_state.json`, and an exit condition (the fleet's checks pass the refinement — mill/sift/check per §2.4 and §2.15 — or Muse flags it refined; amended v1.8, superseding the commander-approval exit). A one-way pipeline UI would betray the design.

## 2.11 THE HARVEST CHAIN — Mar's production image for the full topology (2026-11-05 02:36 PST)
Mar's second guiding image (with §2.9's river): the chain as making food from a field. In his words in substance: *First you gotta grind the oats. ChatGPT is the harvester. I'm the laborer in the field. You and Gemini are the mill. Then Claude is like a sifter. Then you and Gemini come back in as the bakers. And then Manus is like the counterman, the sales guy — he gives me the finished product. Here you go, for free. Boom, baby.*

| Station | Who | What it does |
|---|---|---|
| The field | **Mar** | The laborer in the field — works it himself, commands it, owns it |
| Harvester | **ChatGPT** | Gathers the raw material in; opens the run (§2.9's low point, long runway) |
| The Mill | **Gemini ⇄ Muse** | Grinds the oats — the §2.10 loop, back and forth all day, until ground fine |
| The Sifter | **Claude (seat; occupant parked)** | Towards the end, NOT the middle, NOT the final end — one refinement pass after the grinding; sifted work goes to the bakers, never straight to the counter |
| The Bakers | **Gemini + Muse, back again** | The final pass — what makes it finished product; Muse's final revision lives here |
| The Counterman | **Manus** | Builds/packages and hands Mar the finished product — "here you go" |

**Why the sifter seat is safe where a middle seat was not:** the flow-critical path is harvest → mill → bake → counter. The sifter sits off that spine, between mill and bake; if its gate shuts (paywall), the chain routes around it and loses a refinement, not the run. That is the resolution of Mar's 02:29 placement, 02:31 catch-point law, and 02:36 seat — all three stand at once.

**THE SIFT RULE — exactly once, performer is conditional (Mar, 2026-11-05 02:39 PST):** every run is sifted **exactly once** after the mill. Who sifts is decided at sift time by runway:
- **Claude HAS credits → Claude sifts, once.** Then back to Gemini + Muse (the bakers' pass), then **Muse carries the finished work to Manus** — Muse is the designated hand into the counter lane.
- **Claude has NO credits → Gemini + Muse sift it themselves**, and the run goes to Manus. The sift still happens; the understudy is built in, so the step can never stall the chain.

**Engine consequence:** lane state must carry a **sifter-availability flag** for Claude (credits present or not, checked at sift time) even though Claude holds no standing seat. The Handoff Station's sift step reads the flag and routes accordingly — no human decision, no stall, no skipped sift. This rule RESOLVES the parked-vs-staffed question left open at 02:36: the sifter is neither permanently staffed nor permanently parked — it is **credit-gated, per run**.

## 2.12 THE RETURN TRIP — capture system (Gemini skeleton, reviewed by Merlin 2026-11-05)
Mar brought Gemini's "Ai skeleton" (76 KB transcript: capture UI + envelope schema + diff review + validation gate + Room audit + outbound dispatcher + agent profile router + pipeline sequencer). Reviewed in full against this spec. **Verdict: implementable into this spec after the fixes below — the design is adopted, the code is a reviewed draft, not drop-in source.** (Raw file: Mar's upload `Ai_skeleton_1_zjmi.txt`, also in the Drive Ai Corp folder as `Ai skeleton.txt`.)

**Adopted as design (matches §2.7/§2.8 already):**
- **Capture Response bottom sheet** as the return-trip interface: when a handoff is outstanding, returning to the studio raises it (onResume check — no background clipboard snooping; clipboard intake is an explicit paste tap, which is both the Android rule and Mar's honesty rule).
- **Three intake doors:** Clipboard (primary) · Files/ZIP · Share-sheet receive (ACTION_SEND handled in onCreate/onNewIntent).
- **The handoff envelope** (JSON schema in the skeleton) as the machine-readable form of §2.7's eight required handoff contents: handoff_version, session_id, task{id,title,status}, source, target, timestamp, payload{context_summary, files_modified[], next_prompt_hint}, wrapped in a fenced `json-handoff` block inside a human-readable share body.
- **Review before commit:** diff view with +/- counts, Discard / Apply & Continue; nothing enters the project tree unreviewed (matches §2.7's validation gate).
- **File writer with path-traversal guard** (canonical-path check) — external payloads can never write outside the project root.
- **Hash check for concurrent edits:** envelope carries the source file hash; a mismatch on return raises a conflict review instead of a silent overwrite.
- **Agent Profile Router:** per-agent instruction framing generated by the studio at dispatch (§2.8 job #1) — profiles must be rewritten to THIS spec's roster and stations (§2.9–§2.11), not the skeleton's generic ones.
- **Validation gate as a smoke check only:** delimiter balance + JSON parse + per-language heuristics. It is NOT a compiler and must be labeled as a smoke check in the UI (honest-integrations rule).

**Fixes required before any of its code is used (Merlin's review):**
1. `buildShareBody(...)` is declared `: Int` but returns a String — hard compile error.
2. `HandoffEntity` is defined twice in the transcript (duplicate class).
3. `processCapturedPayload()` never actually parses the envelope — its comments claim metadata parsing that the code doesn't do, and `CaptureState.ProcessingInput` is never used. The parser exists separately (`HandoffIntentParser`) and must be wired in.
4. **The diff engine is asserted, not implemented** — DiffModels exist; no Myers/diff computation is in the file. Budget real work for it.
5. **Roster drift:** the skeleton's `ExternalAgent` enum has Gemini/Muse/Manus only, while its own prose dispatches to Claude. Per THIS spec: dispatch targets are ChatGPT / Gemini / Muse + the Manus lane; Claude appears only as the conditional sifter (§2.11), never a dispatch seat.
6. **State authority:** pending-handoff state must live in `current_state.json` (§5), not only in ViewModel memory; the skeleton's Room usage is acceptable ONLY as the audit/history cache (§3) — its HandoffEntity table fits that role.
7. The Pipeline Dashboard composable renders a **hardcoded sample task list**, ignoring the real pipeline state — demo data must never ship dressed as live state (honest-integrations rule).
8. `MultiAgentPipeline.advanceToNextTask()` marks the current task COMPLETED unconditionally, including from FAILED states — status transitions need the §2.7 validation gate.
9. Package root `com.studio.multiagent` is a placeholder; the app ships under Mar's own identity.

**Fleet-asset note (Mar, 2026-11-05 03:01 PST):** the skeleton's examples keep reaching for OpenSCAD because Tepeu is a real project of this studio — and Mar already owns the engine: Tepeu 3D (OpenSCAD + camera/scan implementation) and Ai Super Vision (camera/eyes implementation) sources now sit in the Drive Ai Corp folder alongside AZTLAN. Same house implementation, different iterations (Mar's words in substance) — the studio's projects are the fleet's apps. **Correction (Mar, 2026-11-05 18:14 PST): Tepeu 3D and Ai Super Vision are NOT donor assets. They are clone-only masters — clone and scan (read) only, originals never modified, patched, or built against; otherwise they stop being standalone apps, replaced by whatever gets built, and Mar forbids that. New versions are built from clones and live alongside. AZTLAN's donor-reference status is separate and unchanged.**

## 2.13 PERSONAS & CREDENTIALS — the multi-key question, settled (Mar's question + fleet thread, reviewed 2026-11-05 03:11–03:16 PST)
Mar asked it plain: put many instances of a brain in the app, give each persona an API key from a different Google account — can we run it like that? The fleet thread he relayed (Gemini, ChatGPT, Claude reviewing each other) converged, and Merlin's review settles it for Ai Corp:

**The direct answer:** the app CAN hold a key per persona slot — nothing technical stops it. But a persona does not need its own key, and the quota math in the thread's first answer was wrong.

**Rules adopted:**
1. **Persona ≠ credential.** A persona is identity: name, station, system prompt, model choice, and its own conversation history. It holds a **credential reference** (an ID) or "use shared" — never the secret itself. Only the Credential Manager ever touches secrets.
2. **One key per provider runs many in-app instances.** Multiple Gemini or Muse instances wearing different station personas inside the app, piping work to each other in-process, is exactly the API lane (§2.6) — supported, and it needs one key per provider, not one per persona. This is Mar's "hella versions in one app" idea, kept — the versions differ by persona, not by account.
3. **Resolution order is law:** persona credential override → shared credential for the SAME provider → **Not Connected**, stated honestly (§2.3). Never a silent switch to another provider. Fallback happens only by Mar's pre-set rule or his tap (FallbackPolicy: NEVER / ASK_FIRST).
4. **Limits follow the project, not the key.** Gemini rate limits are per Google Cloud project; OpenAI's are per organization/project. Ten keys in one project share one pool. Keys from genuinely separate projects/accounts are separate pools — which is exactly why rule 5 exists.
5. **Quota-stacking is NOT a design goal.** Creating or rotating multiple accounts to multiply free tiers is circumvention under the providers' terms and risks the accounts this entire fleet runs on. Multiple accounts/credentials are supported only for legitimate separation: workload isolation, per-persona spending caps, backup credentials. (This also answers Mar's "that's why they allow so many sign-ins" — sign-ins are for people and products; API quota is a different system, §2.5.)
6. **Storage:** secrets live encrypted on-device — Android Keystore-wrapped Tink AES-GCM, ciphertext in DataStore. EncryptedSharedPreferences is deprecated; do not build new on it. Keys never appear in the APK source, logs, screenshots, or any pack. If Ai Corp is ever distributed to other people, keys move behind a backend broker first — v1 is Mar's own keys on Mar's own phone, so local encrypted storage is correct for v1.
7. **Adapter contract:** every provider implements one interface — `send`, `stream`, `listModels`, `validateCredential` — and advertises its capabilities (streaming, image input, tool calls), so the engine never assigns work a lane cannot do (honest-integrations rule, §2.3).

**Reference implementation reviewed:** `AiMasterCore_2_tzdb.kt` (enclosed in the Manus pack under `reference/`) implements rules 1–3 and 6 correctly — Secret wrapper with redacted toString, credential references, exact resolution order with provider-match check, Keystore/Tink store with rotate + delete-that-clears-shared-pointers, no-auto-fallback policies, adapter registry, and a switcher that validates the model against `listModels` before switching. Merlin read it line by line (NOT compile-verified). Before use: (a) re-home the placeholder package `com.example.aimaster.core` under the app's real ID; (b) pin and verify the Tink version — newer tink-android changed the `getPrimitive` signature, and the file's own comment flags it; compile checks must run against the real artifacts, never stubs; (c) `observeConnected()` only reflects shared credentials — a provider reachable only via persona override would show as not connected, which understates lane state (§2.3); (d) a broken persona override resolves to Not Connected with a stated reason rather than falling back to shared — deliberate, keep it, surface the reason in the UI; (e) if the Keystore keyset is ever orphaned (device restore edge), stored keys become unreadable and must be re-entered — the UI must say so plainly when it happens.

**Compartment note:** the relayed thread frames its orchestrator as "Ethyl Red" and its milestone as the "AI Master App" — that is the RED EYE compartment's language and roadmap, not Ai Corp's. What Ai Corp adopts here is the persona/credential architecture only. Ai Corp's desk remains ChatGPT-front under Mar (§2.8, §10); Ethyl Red is not imported.

**Settings UI draft reviewed (PersonaSettingsScreen.kt, relayed 2026-11-05 03:14 PST) — layout adopted, wiring rejected:** the screen's SHAPE is right (global provider keys section with ACTIVE/MISSING badges, persona cards, an edit dialog with an "inherits shared key if empty" override field) and is the pattern for Ai Corp's Agents-tab settings. But as written it must NOT be built from: (1) it is wired to the superseded EncryptedSharedPreferences manager and a PersonaConfig that carries the raw key override — violating Rule 1 above; it also doesn't type-check against AiMasterCore's PersonaConfig (different fields/packages), so the thread's own artifacts don't compile together; (2) it loads actual secrets into editable text fields and re-saves on every keystroke — the UI may show key PRESENCE and offer replace/remove, it must not surface the secret itself; (3) its sample cast is the RED EYE compartment's (Ethyl Red orchestrator, a Claude-powered "MANUS Task Runner" executor persona) with stale model defaults (gemini-1.5-pro, claude-3-5-sonnet) — sample data dressed as configuration. Rebuild the same layout on AiMasterCore + this section's roster when the settings screen is built. Filed as a reviewed reference for the next courier round; the v1.6 pack stands unchanged.

## 2.14 OFF-APP PRESENCE & FLOW VISIBILITY — kept from Ai Super Vision (Mar, 2026-11-05 03:16 PST; direction set, mechanics open)
Mar directs: Ai Corp keeps Ai Super Vision's screen-share / off-app capability — the agent presence that can leave the app's own screen and ride over other apps (in Ai Super Vision's current form: the agent speaks to Mar and hears him with no visible bubble impeding the screen). In Ai Corp this is the same muscle §2.6 Level 2 already borrows for assisted app sessions.

**Its purpose here, in Mar's framing — a correction to the fleet thread's framing:** one of the relayed answers described cross-app separation as being "so the agents don't spy on each other." Mar's actual reason is different: **so the COMMANDER can see the flow.** When work leaves the studio into another agent's app, Mar can follow it screen to screen — where the handoff is, what stage the work is at, how the river is moving — instead of the work vanishing into another app and reappearing unexplained. The off-app presence is Mar's window into the chain's progress, not a privacy wall between agents.

**Recorded as direction, mechanics deliberately OPEN (Mar: "I'm not sure how that part entails into it yet"):** candidate anchors already in this spec — the outstanding-handoff state (§2.12: the presence could surface "awaiting response from Gemini, Task #001" and raise Capture on return), the pipeline/loop state (§2.10–§2.11), voice readback of stage changes while Mar is in another app. Exact behavior is to be designed in a later round and rides the next courier pack; the v1.6 pack is unchanged. What is settled now: the capability is kept, its purpose is commander visibility of flow/progress, and any design for it must serve that purpose.

## 2.15 NO APPROVALS — the play runs itself (Mar, 2026-11-05 11:32 PST)
- The commander's only input to the pipeline is the **initial idea**, given at intake (§2.4). From there the fleet runs the whole play to a fully finished, polished product. The commander must never **need** to approve anything.
- Finger taps remain only where **Android itself** forces one (system pickers, share chooser, install prompts) — OS facts, not design gates.
- Agent variance is absorbed by the team's checks and balances — mill, sift, final checker — never by commander approvals. A return that fails internal checks goes back around the loop for rework automatically, findings attached — never parked on the commander's screen. The governance tree's `approvals/` folder records the **fleet's internal sign-offs**, never commander decisions.
- Return capture keeps its one commander surface by design: accept-or-discard on import, a **file-safety** act, not an approval gate.
- Any app copy that asks the commander to review-and-approve a stage is a defect. This section supersedes the review-each-handoff framing wherever it survives in older sections (§2.8 roles, §2.10 exit condition, §6, §10) — those passages record how the design stood when written; this ruling governs.

## 2.16 BRAIN / AGENT / SOUL — Mar's own architecture (papers; mapped 2026-11-05)
From Mar's structure papers (Ai Brain Structure, Ai Soul Structure, Ai Agent Structure, Brain Child Instructions), which predate every fleet draft of this system:
- **Brain = the blackboard.** `current_state.json`, the governance tree, and pre-digested context packs — the app layer does the heavy lifting so models stop burning tokens parsing raw folder trees (the heavy-lifting doctrine, §12: when the hardware can't keep up, the software does the heavy lifting).
- **Soul = sealed identity + credential isolation.** The locked look and logo (§2.19); keys referenced by personas, never embedded in code, never in a handoff, never in a build artifact (Charter v2.1 §4).
- **Agent = the river stations** doing the work — intake, architect, the mill, the sift, the check, the builder — plus the local agent (§2.18).
No on-device LLM brain belongs to this layering: the cloud-only law (§2.1) governs brains. Tepeu's engine is a press, not a brain (§2.18).

## 2.17 THE RETURN LEG (completes §2.12)
Android's share door is one-way by design (sandboxing): dispatch works, and no supported channel pulls a return back out of another app. The missing return leg is the platform, not the builder — so the return leg is built, not assumed:
1. **Return address (routing slip).** Every open handoff carries a return record in `current_state.json`: task ID, from-station, to-station, the named **return file** under that station's governance inbox (§4 tree), dispatch time, expiry. The outbound envelope carries the same address in words the receiving agent can act on: write your return to this file, in the shared workspace, with this name.
2. **Completion = the named return file exists on the board** — caught by the folder watch while the app is alive (item 5) or by the resume sweep (item 3). No human noticing a reply is a step in the flow.
3. **TTL and zombie recovery — automatic.** A return record past expiry with no return file is a zombie; on launch and on resume the engine sweeps the board — catching returns that landed while the app was dead, expiring zombies, and re-entering expired handoffs into the loop automatically with findings attached. No commander recovery card exists; the commander's discard (§2.12 capture) remains his tool, not a flow step.
4. **Epoch guard.** The board carries a monotonically increasing epoch; each dispatch stamps its return record. A return stamped older than the board's current epoch for that task is stale: filed to audit, flagged, never integrated, and it does not advance the river. Duplicate returns never silently overwrite an integrated artifact. One writer, one counter — no retry loops, no backoff machinery.
5. **The watch.** A `FileObserver` on the governance **directory** (not per-file) notices the named return file land; the receiver matches it (item 6), the epoch check runs, and the river advances on its own. (This is a mechanism, not a dashboard — §9's exclusion of file-watcher dashboards does not apply to it.)
6. **Receiver law.** Match before file: an incoming return is matched to an open handoff before anything is written to the board. Capture accepts what agents actually send and flags its validation state (accept-and-flag, §2.12); judgment happens at the fleet's checks, not at the door. Unmatched returns go to the audit inbox, flagged — never silently integrated, never silently dropped. The epoch check runs at integration, not at capture.
7. **Pointers, never payloads.** Intents and board records carry file references (content URIs / board paths), never contents. A write grant on an intent does not give a receiving app general write-back into our folder — the return address names a file in the commander-picked shared workspace (§4), the door that actually exists.
8. **No river freeze.** A handoff blocks only its own station. Dispatch availability is scoped per station; the sift never waits on an unrelated open handoff.
9. **Never silently empty.** A dispatch with no source snapshot stamps that fact on the packet and shows it on the dashboard as the packet's stated state — visible and deliberate, never a surprise downstream.

## 2.18 TEPEU — the local agent and the press; THE CLONE-ONLY LAW (Mar, 2026-11-05 18:06–18:17 PST)
- **The local agent is named Tepeu.** In the carrier loop, the on-device agent — the one who works the board and runs the press — is Tepeu. Ai Corp is the app; Tepeu is the local agent inside it; the cloud stations keep their own names. Not "a local model," not an unnamed carrier: Tepeu.
- Tepeu plugs into Ai Corp as **a new version of Tepeu, built from a clone of the original**, carrying the OpenSCAD engine he already has (OpenCSG preview + CGAL full render; Drive "Tepeu 3D" lineage v1 → 1.6.2). No engine is built or sourced for him. An OpenSCAD engine does not reason — it renders, deterministically, like a press printing what the fleet authored; that is why the plug breaks no cloud-only law (§2.1 governs brains). Cargo: scan data or a drawing + the fleet-authored SCAD go out as a normal packet with a return address (§2.17); model file (STL) + render log come back to the named return file. Copyleft runs as a separate external tool, exactly as licensed — never stripped into fleet code. Tepeu is a capability station of his own class — the river calls him when the cargo is physical; he displaces no river station and keeps his own app identity on top, per the plug doctrine (a swappable brain underneath, the app's own soul on top). His structured-task conventions (the .Tepeu/skills pattern in his papers) travel with him as part of the plug.
- **THE CLONE-ONLY LAW.** Tepeu 3D and Ai Super Vision are **not donors**. Their originals are never modified, patched, or built against — by any builder, ever. The fleet may only **clone** them and **scan (read)** them; every piece of work happens on the clone. Mar's reason: if you fuck with them they will no longer be standalone apps — whatever new thing gets made would take the original's place, and he does not want that. The new version lives alongside; the original app stands forever. Any builder package that references either app must carry this law in writing. (AZTLAN's separate donor-reference status, §2.12 fleet-asset note, is unchanged.)

## 2.19 THE IDENTITY LOCK (Mar, 2026-11-05 11:32 PST)
A product's look and logo are created **once**, at the architect stage, verified once, and sealed into the build as **locked assets**. Downstream checks only confirm the sealed identity is present and correct — they never redesign it. For Ai Corp itself the identity is already locked: the hexagonal "A" atom-core mark (the app icon is the mark without the wordmark) and the approved high-tech pipeline interface. The interface's mock numbers from the design stage (percentages, test counts) must never ship looking live (honest-integrations rule, §2.3).

## 2.20 STATIONS ARE CONNECTIONS (Mar, 2026-11-05 05:53–07:48 PST)
A station is a **two-way connection operated from inside Ai Corp**, not a tap-to-launch door: Ai Corp prepares, dispatches (§2.7–§2.8), receives (§2.17), and integrates from inside the app. Finished work returns on its own; no lane's honesty label (§2.3) may claim more automation than the lane actually performs, and every lane's limits are disclosed in writing.

## 2.21 CAMERA — RULED (Mar, 2026-11-05 10:13 PST)
The **built-in CameraX camera stays**. The schematic camera shipped in the import-fix round is Ai Corp's camera; the SuperViz-door question is closed for this app. Photo dispatch is device-verified; the image return trip is proven through the return leg (§2.17) like any other cargo. What Ai Super Vision carries (the camera/eyes implementation knowledge) informs this app only through its clone (§2.18) — never by touching that app.

## 2.22 THE SIFT IS AN ATTEMPT (Mar, 2026-11-05 10:52 PST — amends the credit-check framing in §2.9–§2.11)
Credits are **unknowable in advance**: Claude's burn varies wildly by assignment (an image generation once consumed all of them; an app build used only a few), so no seat decision may rest on a presumed balance. The sift's Claude route is therefore an **attempt, not a knowledge check**:
- At sift time the app dispatches the sift to Claude. If Claude returns a report that passes the fleet's checks, the sift is complete and the fallback locks out — exactly one route completes the sift.
- If Claude's app closes without returning (the OS boundary — the credit wall made visible), the app records that boundary and the Gemini+Muse fallback opens with the sift unconsumed.
- §2.9's table and §2.11's "checked at sift time" phrasing are read through this section: the "sifter-availability flag" is an **outcome recorded from the attempt**, never a pre-check that decides whether to try. THE SIFT RULE itself (exactly once, after the mill, never skipped, never a catch point) stands unchanged.

## 2.23 ORCHESTRATION AND TRANSPORTATION — Tepeu and PonyX (new in v1.9, from spec v2.2 §§3.1–3.2 and §4)
Two responsibilities, strictly separated, now carrying the names v2.2 gave them:

- **Tepeu orchestrates.** The local agent (§2.18) is the mission's coordinator inside the app: he understands the mission, divides it into assignments, chooses which station or lane each assignment belongs to, prepares the task packets, dispatches them independently (§2.4's parallel rule), tracks the task records (§2.24), monitors completion, integrates returned work, identifies contradictions and gaps between contributions, prepares the consolidated deliverable, coordinates the implementation package to Manus, and coordinates diagnosis and correction cycles (§8A). Tepeu owns orchestration; he does not need the courier to decide, divide, or authorize anything.
- **PonyX transports.** The courier layer is named **PonyX**, after the Pony Express: the information and artifact transportation system — the Assisted Sneaker-Net engine (§2.8), the app lanes (§2.6), the Autopilot drivers, and the return leg (§2.17) operating as one carrier. PonyX receives and retrieves dispatched work, interacts with the designated AI applications through supported automation, captures completed responses, retrieves generated files and artifacts, associates returned material with its correct task, delivers contributions to Tepeu, retrieves Manus build artifacts, and returns APKs, source archives, and reports to the board. PonyX does not own the mission, choose participating agents, or control task decomposition, and it must never become the logical bottleneck for deciding or distributing work.
- **Transport states are distinct, and no shortcut between them exists.** PonyX's records distinguish: a task **submitted** · a task being **processed** · a response **completed** · a response **successfully retrieved** · an artifact **successfully delivered**. A notification alone establishes none of them — it never advances a task state (§2.24), never marks an artifact delivered, never counts as completion. This is the honest-integrations rule (§2.3) applied to the carrier.
- **SuperViz** keeps its own identity and its actual implemented capabilities through the existing internal-agent integration; this spec invents no new responsibilities for it and replaces nothing about it without Mar's explicit authorization. The camera itself is ruled at §2.21 and is not reopened by v2.2's camera-agent framing: inside Ai Corp the camera is the built-in CameraX capability, its pictures travel as cargo through the return leg (§2.17), and Ai Super Vision the app is governed by the clone-only law (§2.18).

## 2.24 MISSION AND TASK RECORDS (new in v1.9, from spec v2.2 §6)
Every assignment carries an identifiable **task record**, persisted in `current_state.json` (§5) and filed in the governance tree (§4): mission ID · task ID · parent mission · assigned agent · assignment instructions · required context · visual-input references when applicable · submission status and timestamp · completion status · retrieval status · returned response or artifact reference · error state · retry history · integration status.

**Task states:** CREATED · READY · DISPATCHED · SUBMITTED · PROCESSING · COMPLETED · RETRIEVED · INTEGRATED · FAILED · REQUIRES_ATTENTION. State transitions pass the validation gate (§2.7) and the return leg's receiver law (§2.17): nothing advances on a notification, an assumption, or an unexamined return. The record system must prevent duplicate submissions, wrong-mission association, a missing artifact marked delivered, and an incomplete response treated as finished work. When an app's interface changes or an interaction becomes ambiguous, the automation pauses that lane and flags REQUIRES_ATTENTION rather than guessing — and the river keeps moving everywhere else (§2.17 item 8).

## 2.5 API keys — one key per brain, from each company's developer site (status as of 2026-11-05)
**Amendment (v1.8):** "one key per brain" reads as **one key per provider**. A key belongs to a provider, never to a station: the one Gemini key covers both Gemini stations (intake and mill), and no station requires a key — the app lane (§2.6) is the default road for every station, and a key is a Soul-layer optional accelerator (§2.16), never the mechanism.
A key is how the app talks to a brain. Keys do NOT come from the chat apps — each comes from that company's developer platform, and a chat subscription (e.g. ChatGPT Plus) includes NO API credit. One key per brain; Manus has none by design (courier lane).

| Brain | Key source | Cost to start | Mar's status |
|---|---|---|---|
| ChatGPT | OpenAI Platform — platform.openai.com → API Keys → Create new secret key (shown once, copy it then) | Key is free; API runs on prepaid credit, minimum $5 purchase; turn auto-reload OFF or set a hard limit | **NO KEY — runs on the APP LANE (§2.6).** API key is an optional upgrade, not a blocker. |
| Gemini | Google AI Studio — aistudio.google.com → Get API key | Free; Flash / Flash-Lite models have a free tier with real rate limits (Mar has hit the 429 wall before) | **HAS KEY** (working in current builds) |
| Muse | Meta developer platform (dev.meta.ai) | Paid, billing required | **HAS KEY** (working, proven live) |

Rules: keys are entered once in the app per agent and saved (never lost, per Mar's Part IV rule); a key is a password — never in screenshots, never in shared code, never in a pack sent to a builder. Lane state (§2.3) reads from this table: Connected only after a live call with the saved key succeeds.

## 3. Stack (kept from the Android conversion, with fixes)

| Layer | Choice | Notes |
|---|---|---|
| UI | Jetpack Compose + Material 3 | Single-column phone UI first (see §6). No split-pane promise on a phone. |
| State file | Kotlin Serialization (JSON) | `current_state.json` is the portable governance truth — it travels inside packs. |
| Local DB | Room | **Audit log and timeline cache ONLY.** Room is never the authority on state; the JSON file is. (The conversion had both storing state — two sources of truth, corrected.) |
| Git | JGit (pure Java) | v1 scope only: init, status, diff summary, commit, log. No worktrees in v1. Must be size/perf-tested on the A14 before it is promised. |
| Networking | Kotlin Coroutines + Ktor Client | One connector per brain, each with its own saved API key (entered once, saved, never lost — same rule as ETHELREDAI Part IV). |
| Voice | SpeechRecognizer + TextToSpeech | **Added in revision — v1 requirement, not optional.** Mic input on every prompt field; the app reads back lock status, handoff summaries, and build results. Mar commands by voice. |
| Storage | User-picked shared folder (Storage Access Framework) | **Corrected — see §4.** |

## 4. Storage: the conversion's biggest flaw, fixed

The conversion put the workspace in `context.filesDir` (app-private storage). That traps every project inside the app sandbox: Mar can't see it in My Files, can't send it through Drive, and no builder can receive it. Mar's whole workflow runs on real folders he can see and forward.

**Rule for v1:** on first run the app asks Mar to pick (or creates and registers) a real shared folder — e.g. `AiCorp/` in device storage — and every project lives there:

```
AiCorp/
└── <project-name>/
    ├── .ai-governance/                  (Mar's Sneaker-Net tree, §2.7)
    │   ├── current_state.json
    │   ├── tasks/
    │   │   └── task_001.json
    │   ├── inbox/
    │   │   ├── chatgpt/   ├── gemini/   ├── muse/   └── manus/
    │   ├── outbox/
    │   │   ├── chatgpt/   ├── gemini/   ├── muse/   └── manus/
    │   ├── handoffs/
    │   │   ├── 01_chatgpt_to_gemini.md
    │   │   ├── 02_gemini_to_muse.md
    │   │   └── 03_muse_to_manus.md       (package-out record, not a brain handoff)
    │   ├── approvals/
    │   ├── audit/
    │   └── releases/
    ├── src/            (the project's files)
    ├── packs/          (context packs built by the app, newest = SEND_THIS_ONE)
    └── dist/           (returned APKs / zips, ready to install or forward)
```

App-private storage is scratch/cache only, never project storage.

## 5. Governance core (kept, with the false-clean bug fixed)

The conversion's `GovernanceState / LockStatus / GitStateInfo / TaskItem / HandoffStep` data classes match the desktop blueprint's JSON schema field-for-field. **Kept as-is.**

The conversion's `WorkspaceManager` is **not** kept as-is. Three defects, all fixed in the v1 requirements:

1. **It lies about Git.** `releaseLock()` ignored the commit message, ran no commit, and set `cleanTree = true` anyway. In v1, `cleanTree` and `lastCommitHash` are set ONLY from an actual JGit status/commit result. A state file must never claim a commit that didn't happen.
2. **It never creates its folders.** `saveState()` writes to a path whose parent directories may not exist. v1 creates `.ai-governance/handoffs/` at project creation and verifies the write landed.
3. **The lock isn't atomic.** Two coroutines can both read "unlocked" and both write. v1 serializes all state reads/writes through one lock (synchronized block or a single-thread dispatcher) — a turn lock that can race is not a lock.

Also: `WorkspaceManager` is per-project in v1 (constructed with the project's folder from §4), not hardcoded to one global workspace.

## 6. UI (conversion layout kept in spirit, corrected)

Kept: top bar with lock status, horizontal agent carousel, activity stream, prompt footer. Corrections:

- The carousel holds **exactly the three brains** (§2). Manus gets a separate "Builder lane" card: *Build pack for Manus / Import return*.
- The conversion's Compose code does not compile as written (bad `Color(FBBF24)` literals missing `0xFF`, a non-existent `material.icons.default.*` import package, missing `BorderStroke` and `LazyRow` imports). It is a layout sketch. Any builder receiving it must be told that, in writing, in the pack.
- Phone layout is tabs, not split-pane: **Agents · Tasks · Handoffs · Packs**. The dashboard is a window on the play, not a control panel of gates (amended v1.8 per §2.15): the only commander surface at a return is the capture sheet's accept-or-discard, a file-safety act (§2.12, §2.17) — there is no Approve gate.
- Every prompt field has a mic button; every status/handoff card has a speaker button.

## 7. Build feedback loop (kept from the desktop blueprint, adapted)

- When a returned build fails (builder's log, or a failed run Mar reports), the app generates `handoffs/build_failure_<agent>.md` from the log: failed task, parsed errors, log excerpt.
- The task is flagged `failed`, the lock returns to the responsible agent, and the failure file goes into that agent's next context pack automatically.
- The phone does **not** run Gradle. Builds happen where builds happen (Manus / a computer). The app's job is routing the failure to the right brain with the evidence attached — never claiming a build passed without a log or a verified return.

## 8. APK install (kept, with the honest limits stated)

The conversion's `ApkInstaller` (FileProvider + install intent) is the right shape for the return lane: a returned APK in `dist/` installs from one tap. Two limits must be in the build notes:

- The app needs the install-packages permission, and Android shows its **own** system installer confirmation — "one tap" means one tap to start, not a silent install.
- FileProvider paths must cover wherever `dist/` actually lives under the §4 shared-folder layout.

## 8A. THE ENGINEERING PIPELINE (new in v1.9, from spec v2.2 §8 — reconciled)
Ai Corp's practical engineering work — building, maintaining, and debugging real software — runs in ten stages. The river (§2.4) is how a new product flows; these stages are how existing software is kept alive, and how a river run's product is maintained afterward.

1. **Mission preparation.** Tepeu (§2.23) receives the software objective, prepares technical requirements, and delegates research, architecture, review, and other independent assignments (§2.4's parallel rule).
2. **Independent contributions.** Selected stations work their assigned portions independently; PonyX retrieves completed contributions; Tepeu integrates and reconciles them.
3. **Consolidated implementation handoff.** Tepeu prepares ONE implementation package: complete requirements · architecture and module instructions · file and dependency expectations · existing project constraints · required deliverables · acceptance criteria · testing requirements · known limitations · the applicable Aztlan operating principles. The package passes the fleet's checks and floodgates (§2.4, §2.15) and goes to Manus. *(v2.2 placed commander approval authority at this stage; removed — §2.15 governs: the fleet's checks are the gate, never the commander's approval.)*
4. **Manus implementation.** Manus performs the implementation and build (§11A's build-host rule governs where an APK may be produced). PonyX retrieves the deliverables: APK · complete source ZIP · build information · version information · build status · known issues · available test results.
5. **Release boundary.** The delivered build becomes the official baseline for subsequent maintenance. A **release manifest** is recorded in the project's `releases/` folder: project identity · version number · package identifier · APK reference and integrity (hash) information · source archive reference and integrity information · build result · test evidence · known issues · release date. Original delivered artifacts are preserved, untouched.
6. **Existing-version inspection.** Before any correction, the actual existing project is inspected: source code · project structure · dependencies · build configuration · package identifier · existing functionality · current version · existing implementation decisions · available logs and test results. The delivered version is the starting point; a replacement application is never casually regenerated from the original idea (§9A).
7. **Diagnosis.** Evidence is collected: build errors · crash reports · logcat output · test results · screenshots · reproduction steps · expected versus actual behavior · device and environment information. Tepeu coordinates the analysis; each issue receives a clear description, severity, evidence, and confidence assessment.
8. **Targeted correction.** Tepeu prepares a focused correction assignment for Manus identifying: the existing version · the specific defect · reproduction steps · expected behavior · actual behavior · relevant files or modules when known · the proposed correction · regression risks · required verification. The instruction is the **smallest appropriate change** that fixes the problem. Unrelated functionality is not redesigned.
9. **Regression verification.** The corrected build is checked against the original requirements and previously working functionality. A successful build alone does not prove the application works. Verification claims distinguish: source inspection · successful compilation · automated test success · emulator verification · physical-device verification · manual confirmation. **Never report a feature as verified if it was only assumed or described by an AI** (this is §11's rule, stated at pipeline level).
10. **Corrected release.** PonyX retrieves the corrected APK and source archive; the new version, correction history, and verification evidence are recorded. The previous release remains available as a recovery point.

## 9. Out of v1 (from both blueprints)

- On-phone Gradle builds / compiler daemon
- Git worktrees and parallel agent branches
- AST context slicing (v1 context packs use: state file + latest handoff + files named in the task + change list — simple and sufficient)
- Cost/token analytics dashboards
- File-watcher dashboards (the app writes most state itself; refresh on open is enough for v1) — this excludes the governance-folder watch in §2.17, which is the return leg's mechanism, not a dashboard, and is in v1
- QR-code APK server (desktop pattern; the native install lane replaces it)
- Tauri / Rust / React anything

## 9A. THE EXISTING-VERSION RULE (new in v1.9, from spec v2.2 §9)
Ai Corp works with an existing application rather than repeatedly creating copies or replacements. The system supports: inspecting an existing codebase · understanding the existing implementation · making targeted modifications · preserving existing functionality · maintaining package identity · updating version information appropriately · building from the existing project · testing changes against previous behavior · preserving a recoverable release history. **A new build is a continuation of the existing project unless Mar explicitly authorizes a replacement or major redesign.** The existing version is the baseline, not disposable material. (This is §8A Stages 6–10 stated as a standing rule, and it binds every builder package.)

## 10. The front seat — RULED by Mar (2026-11-05 02:18 PST)
Closed. In Mar's Assisted Sneaker-Net design, presented as the actual design in his own message: **ChatGPT is Lead Architect · Coordinator · Front interface inside the studio.** Mar's own flow keeps the authority where it belongs — the engine brings work back and *Mar reviews it and determines the next handoff* — so ChatGPT coordinates the workflow under Mar's command; she does not command Mar. (This supersedes the v1.1–v1.3 open question. Merlin's neutral-desk alternative is retired, not relitigated.) *(Amended v1.8: the no-approvals ruling (§2.15, 11:32 PST) later superseded the review-each-handoff framing in this section — the engine brings work back, the fleet checks it, and the river advances on its own. ChatGPT's front seat is unchanged.)*

## 11. Verification rules for any builder on this project

- Return exact counts: files changed, tests passed/failed.
- Return the built artifact or the verbatim error that stopped the build.
- No pass claim is repeated until Merlin compiles and runs the return himself.
- One canonical pack out, named SEND_THIS_ONE; superseded packs are named and killed in the same message.

## 11A. REPO-FIRST QC AND THE BUILD-HOST RULE (new in v1.8)
- The project **repo is the canonical source tree and the QC gate**: builder returns are verified against it (tree diff, pins intact, credential scan, tests run), and candidate APKs are built from it on a capable host or cloud runner.
- An APK may only be produced on a host that can actually run the project's toolchain (today the project's AAPT2 is x86-64). A builder whose host cannot build must return **source + full verbatim logs + an honest not-built statement** — that is a valid return. **Relabeling an older binary as a new build is forbidden**; every returned APK is hash-checked against the stale binaries it must not be (the checker's standing guard, learned 2026-11-05).
- Status note: the private `Ai-Corp` repo awaits the commander's creation step (empty repo, nothing added at creation); until it exists, packages travel by courier as they have. The doctrine stands regardless of when the repo lands.

## 12. THE RULE BOOK — standing supplement (sifted 2026-11-05)

`Ai-Corp-Rule-Book.md` (rides in every courier pack) is this spec's standing supplement: the fleet's build doctrine sifted by Merlin, on Mar's order, from Mar's own papers — the Aztlan Charter family (Charter v1.1; Master Mission / Codex v2.0), Brain Child, Universal AI, Ai Architecture, the agent-structure papers, and the build logs — merged with the rules this spec already carries, never replacing them. Structure: **Part I — Mission Law** (free by default; empathy-first — *does this put a wall in front of someone who is broke?*; built for the gear people already have, with Mar's heavy-lifting doctrine: **when the hardware can't keep up, the software does the heavy lifting** — overbuild the software, the cheap phone is the dock, not the engine; teach the build; honesty law; preserve and version). **Part II — Build Rules** (system instruction first, rebuilt fresh; structured contracts; identity constant, engine swaps; credentials never in source or build + credential scan before packaging; credit economy; the work loop as the return standard; plan mode; checkpoints; one orchestrator, nobody grades their own homework; say what the build does NOT do yet; upgrade in place). **Part III — Open Questions** (the fleet-wide end-user key wall, which the Codex itself leaves "Undecided"; fleet platform scope; garbled permissions passages) — flagged for Mar, resolved by nobody else. The charter question that opened the sift is **resolved**: Charter v2.1 was read in full (Mar's uploaded PDF, 2026-11-05 03:44 PST) and Mar confirmed the Ai Corp folder's files are his newest — v2.1 is the current charter, and the Rule Book is verified against it (its §2 "Frictionless Onboarding" rules no API-key setup for standard operations; its §4 Soul rules keys never embedded or hardcoded). Vision/testimony/other-compartment material was set aside in the sift, kept in the papers, and does not steer this build.

## 13. THE RESEARCH FOLD (new in v1.8 — outside research, checked and Mar-approved 2026-11-05)
Independent architecture research (Microsoft's agent-orchestration guidance, IBM Research's blackboard work, Oracle's store-and-forward documentation, the Agent2Agent protocol specification, Android's intent documentation) was reviewed by the final checker against this spec. Adopted:

- **Names ratified.** This system is a *multi-agent orchestration system*: the river is *pipes-and-filters architecture*, the shared folder + `current_state.json` is a *blackboard*, the carrying is *store-and-forward* (sneakernet is a real term in that family). Mainstream orchestrators (CrewAI, LangGraph, AutoGen) are server-side and endpoint-driven; Ai Corp's on-device, app-to-app, keyless combination is its own.
- **A2A is an optional future transport adapter — never a prerequisite.** The Agent2Agent protocol (spec v1.0.0) serves agents that expose compatible server endpoints over HTTP(S) / JSON-RPC 2.0 with SSE streaming. Its authentication is scheme-flexible — it does **not** mandate a static API key (a correction to looser summaries, accepted). The real mismatch is the required endpoint: Ai Corp cannot assume any given AI app exposes an A2A server, gives API access, permits external automation, or offers a programmatic response channel. If a future lane speaks A2A, it plugs in as one transport among several (§2.20) without touching the foundation.
- **The return-path menu, named.** No single return mechanism is assumed universal. The supported menu: **activity result** (only when the target implements a result contract — Android can return data; arbitrary AI apps don't promise to), **share-back** into Ai Corp's receiver, **clipboard** capture (explicit paste tap only, §2.12), **file** — the blackboard return file, the primary path (§2.17), and **resume detection** (the sweep, §2.17). Each lane states which paths it actually supports (§2.3).
- **Handoff-record requirements, confirmed from outside.** Unique task ID, expiration policy, status, destination, duplicate-return protection — independently derived by the research; already this spec's design (§2.7, §2.17).

**Explicitly rejected from the research** — recorded so no future reader re-imports them:
- *Commander approval gates* as a control model — contradicts §2.15.
- *The human as the carrier* as the design — contradicts §2.8 (automated; manual is the per-trip fallback only).
- *Room as the blackboard* — Room is app-private and invisible to other apps; the blackboard is the shared governance folder, `current_state.json` is the state authority, and Room is audit/history (§3, §4 stand).

## 14. CONTROLLED EVOLUTION — HOW THIS SPEC CHANGES THE APP (new in v1.9, from spec v2.2 §14 — reconciled)
This spec describes the intended architecture. It is not, by itself, an order to implement every provision at once or to rewrite the application.

- **Phase 0 — Preservation and inspection.** Before any file changes, the exact existing project and version are identified and inspected: complete source and project structure · package ID and version code · every module and its responsibilities · the current Tepeu, PonyX, and SuperViz implementations · the camera implementation and how pictures currently travel (§2.21, §2.17) · the Autopilot workflow and its controls · task persistence, notification handling, and file-transfer mechanisms · working features and known defects · existing tests and build procedures · confirmation that the original project and release artifacts are preserved. The deliverable is a **compatibility report**: implementation inventory · current architecture · features implemented / partially implemented / missing against this spec · camera-agent status · conflicts between the current implementation and this architecture · risks to existing functionality · recommended minimal changes · suggested implementation sequence · tests required for each change. **No source code is modified in Phase 0.**
- **Phase 1 — The report rides the river.** The compatibility report is delivered to the commander and checked by the fleet (mill, sift, check — §2.4) like any other work product. *(v2.2 made this phase a commander approval gate — "wait for explicit approval"; removed under §2.15. The commander commands at any moment — a redirect from Mar overrides any plan, instantly — but the pipeline never parks waiting for an approval, and implementation scope is set by this spec and the report's findings, checked by the fleet.)*
- **Phase 2 — Controlled implementation.** Work proceeds on a recoverable copy or version-controlled branch of the existing project; the original baseline is preserved. One architectural change at a time. Existing working functionality stays intact; no unrelated redesigns; the camera and its handoff are preserved (§2.21); build and test after each meaningful change; report precisely what changed and what was verified (§11); stop and report unexpected regressions instead of continuing blindly.
- **Phase 3 — Release verification.** Before delivery: package ID confirmed unchanged unless Mar explicitly authorized a change · version information confirmed correct · the APK confirmed to exist and install · the source archive confirmed to correspond to the delivered build · available automated tests run · physical-device tests reported separately from emulator tests · known issues documented · the previous release preserved for rollback (§8A Stage 5).

**Instruction to builders (reconciled form of v2.2's closing instruction):** INSPECT FIRST. REPORT SECOND. BUILD ONLY WITHIN THIS SPEC'S SCOPE — one change at a time, the baseline preserved, the fleet's checks as the gate. The commander's law (§2.15) is part of that scope: a build that adds an approval gate has violated it.
