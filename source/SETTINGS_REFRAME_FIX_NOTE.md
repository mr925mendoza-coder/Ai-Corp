# AI CORP — SETTINGS REFRAME FIX (for Manus, from Mar via Merlin)

**One file, drop-in.** Replace:
`project/app/src/main/java/com/aicorp/studio/settings/PersonaSettingsScreen.kt`

Base tree: this patch was written against the **importfix return tree** — the
current build on Mar's phone. Apply it on top of that tree, nothing else.

## The problem (Mar, from his own phone)

Settings opened with four red **MISSING** API-key walls. That is the design
upside down. Ai Corp is an **automated sneaker-net**: the agent apps already
installed on the phone are the lanes, and Ai Corp carries work between them.
**API keys are optional accelerators, never the entrance.** Charter §2:
standard operations require no API-key setup. A Settings screen that leads
with key alarms tells the commander the app is broken without keys — false
by design.

## What this file changes (framing only)

1. **The screen opens with LANES — HOW WORK TRAVELS.** One card per app lane
   (ChatGPT / Gemini / Muse), each badged **APP LANE**, stating that work is
   carried into the installed app and returns the same way, with one honest
   line on its accelerator-key state ("on file" / "not added — optional").
   The Manus courier-lane card moved up into this section, and a note states
   the sift rule (Claude sifts only with credits; otherwise Gemini + Muse).
2. **Keys are demoted** under **OPTIONAL ACCELERATORS — API KEYS (NOT
   REQUIRED)**, with the doctrine line on screen: the river runs on the app
   lanes with zero keys; nothing is blocked by a key that is not added.
3. **The red MISSING badge is gone.** Not-set now reads **NOT ADDED** in a
   neutral color; set reads **ON FILE**. The button reads **Add key
   (optional)**. Card copy says the lane works without a key and a key only
   adds the API accelerator.
4. **Persona wording follows:** "Inherits shared key (if one is added)";
   the edit dialog's credential section is titled **API key (optional)**.
   The remove-key dialog now says personas fall back to the app lane —
   removing a key removes only the accelerator.
5. Screen title is now **Lanes, Personas & Keys**.

## What this file deliberately does NOT change

- Every credential mechanism: presence-only cards, the enter-key dialog
  (empty field, single write on confirm), replace/remove flows, the
  encrypted store, catalog, and repository — all untouched.
- Persona editing and the PersonaSwitcher path, including its error copy —
  untouched. Switching a persona's provider/model still goes through the
  switcher exactly as before.
- No other file is modified. No new dependencies. No manifest change.

## Honesty note

Written and line-reviewed by Merlin against the importfix tree; **not
compiled on Merlin's machine** (no Android SDK there). Your build is the
compile check, same as the import fix. Braces/parens balance-checked and
every changed string grep-verified against the base file before packing.
