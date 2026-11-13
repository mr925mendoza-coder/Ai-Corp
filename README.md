# Ai-Corp
Ai Corp is an Android app that turns one phone into a full AI build studio. You give it an idea; it runs the whole river itself: Tepeu, Gemini, ChatGPT, Claude, Muse, and Manus. It carries every handoff between the AI apps itself and returns a finished product: APK, source files, walkthrough.


**What it is:** An Android app that turns one phone into a full AI software studio. You give it one thing — the initial idea — and the app runs the whole build itself, start to finished product, by operating the AI apps already installed on the phone (ChatGPT, Gemini, Claude, Muse, Manus). No API keys for standard operations: Ai Corp enters those apps through the same human interface a person uses — and the way it does that is the engine of the whole app, below.

## The engine — how it works through native Android accessibility

Ai Corp declares and runs **its own Android AccessibilityService** — the same native framework Android built for screen readers like TalkBack. That service is the one door into every other app, and it works like this:

- **The one human step:** You switch the service on once in Android Settings → Accessibility. That is the only setup the app ever asks for — Android reserves that switch for a human finger, and after it, the app drives.
- **The eyes — the node tree:** Through the service, Ai Corp receives the foreground app's **accessibility node tree** (`AccessibilityNodeInfo`): a skeleton of every part on the screen — each element's text, content description, view ID, class, screen bounds, and whether it is clickable, editable, or scrollable. The service is built with `canRetrieveWindowContent="true"`, so it can read that tree inside other apps' windows. It does not see pixels first; it sees the labeled structure of the screen.
- **Finding targets:** To act, it searches the tree for the control it needs by its label — exact text match first, then contains-match — using only nodes that are enabled and visible, and walks up the node's parents until it finds one that accepts a click.
- **The hands — node actions and gestures:** It acts through the tree itself: `ACTION_CLICK` to press, `ACTION_SET_TEXT` to type into fields, `ACTION_SCROLL_FORWARD` / `ACTION_SCROLL_BACKWARD` to move through a conversation, and global actions for Back and Home. The service is built with `canPerformGestures="true"`: when a control publishes no clickable node, it falls back to `dispatchGesture` — a real tap at the center of the node's on-screen bounds.
- **The loop — act, re-read, verify:** After every action it throws the old tree away and reads a **fresh** tree, then checks that the screen actually changed the way the action intended. Nothing is assumed. A stage is only done when the re-read proves it.
- **The ears — events:** The service receives accessibility events as the phone changes — window state changes, content changes, notifications (`TYPE_WINDOW_STATE_CHANGED` and family). Combined with a `FileObserver` watching the workspace folders, that is how the app notices an agent has finished and a return has landed.
- **The drivers:** Autopilot holds one driver per agent app, keyed to that app's package name, with per-app knowledge of where its controls live. The drivers never hold a stale service object: Android can unbind and rebind the service mid-run, so the code re-obtains the **current** binding (`AgentAccessibilityService.current()`) inside every poll and fails fast with an honest reason if the binding is gone — a dead binding is never polled in silence.
- **Harvesting answers:** When an agent replies, the driver finds that app's **Copy** control in the fresh tree — searching both scroll directions, waiting out toolbars that render late, retrying discovery — clicks it, reads the clipboard, and **verifies the payload is the real reply** before the stage counts as complete. The reply is then saved to a file; the saved file is the durable record, never the clipboard.
- **The second sense — sight:** Some screens publish thin trees. For those, Tepeu has eyes: **screen sharing via Android's MediaProjection** (you approve the capture at Android's consent prompt — another switch the OS reserves for a human) and the camera through SuperViz. Vision is the backup sense for when the skeleton is blind — never a fake reading passed off as the tree.
- **The honest blindness:** Custom-drawn surfaces (games, canvas-drawn UIs, some embedded web views) publish little or no tree, and screens marked `FLAG_SECURE` (banking, DRM) are invisible to the service entirely. The app flags those instead of pretending to see them.

## Tepeu — the identity inside

One unified on-device identity, **Tepeu**, works the engine through four capabilities in one office:
- **Architect chat** — where your idea goes in and gets framed
- **SuperViz** — camera, vision, and screen sharing
- **PonyX** — the courier and mailroom: carries work out to the AI apps and carries returns back. Transport only; it never decides
- **Autopilot** — the screen control described above

## The workspace and the record

On first launch you pick a folder and the app creates its workspace: `tasks`, `inbox`, `outbox`, `handoffs`, `audit`, `releases`, `src`. One file — `current_state.json` — is the single source of truth for where every job stands; the database is audit and history only. Every mission moves through ten states: created, ready, dispatched, submitted, processing, completed, retrieved, integrated, failed, requires attention. Work is packaged as an envelope: the task, a pre-digested context pack, and a routing slip naming exactly where the return must come back to.

## The river — the build pipeline

Every job flows through the same stations in order:
1. **Gemini — Intake** frames the idea into a brief
2. **ChatGPT — Architect** designs the build; the look and logo are checked here, once, then sealed as locked assets
3. **Gemini ⇄ Muse — the Mill** build and refine back and forth
4. **The Sift** — Claude gets the attempt; if his app refuses or closes without returning, the app records that OS boundary and the Gemini + Muse fallback opens with the sift unconsumed. One completed Claude report completes the sift and locks the fallback out
5. **Muse — Check** compares the built product against what the sift approved
6. **Manus — Builder** produces the final build
7. **Finished product** — APK, source zips, and a plain-language walkthrough on the shelf

Four floodgates guard the flow — the mill's exit, the sift, the check after the sift, final delivery. They are fleet-internal: a failed gate loops the work back automatically. They are never approvals asked of you.

## The return leg

When an agent returns work, PonyX runs one motion: watch for it (events + file watch), act on the return's own name, follow it into the app by the accessibility path above, recognize the named return file, carry it back, and verify it exists, non-empty, on disk. Only then is anything marked picked up or integrated. A notification alone never advances the work.

## The rules it runs under

Your only input is the initial idea. No stage asks your approval; the fleet absorbs variance with its own checks, and failures route back around the loop on their own. The only taps you make are the ones Android itself reserves for a human — enabling the accessibility service, the screen-capture consent, a system picker. Keys are never embedded or hardcoded; standard operations need no API-key setup at all, because the app never calls the AI services' APIs — it walks through their front doors, on their screens, like a person.

## Where it stands, straight

The current build line runs on Mar's phone. Baselines are split by part: v0.8.3 is where the reasoning works right, v0.8.6 is where screen sharing finally worked, v0.8.7 is the safe rollback keeping the 8.6 eyes on the original request path. The agent package IDs are confirmed from the Google Play listings (2026-11-13): **Muse = `com.facebook.aura`**, **Manus = `tech.butterfly.app`** — the code previously carried two wrong values (`com.facebook.stella`, `im.manus.app`), corrected in this snapshot. Still owed: a full return-leg pickup proven end-to-end on a real return.

Copyright © 2026 Mario Ruiz Mendoza — Aztlan Digital Media. Licensed under the Apache License, Version 2.0 — see `LICENSE` and `NOTICE`.
