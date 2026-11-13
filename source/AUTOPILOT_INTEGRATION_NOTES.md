# Native Autopilot Integration Notes

## What was added

An optional Autopilot module now lives under `com.aicorp.studio.autopilot`. It uses Android Accessibility to launch the configured ChatGPT, Claude, Gemini, Muse, and Manus apps, enter the stage prompt, wait for the visible response, and feed that response to the next stage. It does not use the app's Gemini credential or any model API key. Existing Tepeu chat, manual Android share dispatch, review/return flow, PonyX mailroom, and Finished Product Export remain available.

The dashboard's Native Autopilot panel provides the task entry field, Accessibility settings shortcut, foreground status, Stop, Resume/retry, and explicit approval at the Manus build or a smoke-check hold. The runner has a cumulative 25-step cap across resumes; approval is transient and must be given again after process death. Prompt entry must be verified before Send is tapped. It does not silently replace the clipboard.

Prompts and captured responses are stored in app-private local run files. The installed agent apps submit prompts through their own accounts/services and applicable account/privacy settings.

PonyX notification listening is now status-only: generic words such as “ready” no longer advance an Autopilot stage or cause the newest unrelated project file to be treated as a captured artifact.

## Required device setup

The user must install the target agent apps and explicitly enable **AI Corp Autopilot** in Android Accessibility settings. Android 13+ notification permission is requested when starting, so the foreground run can present its ongoing status. The user must start each run from the dashboard. The service runs one target app at a time in the foreground and can be stopped from the Autopilot panel.

The supplied Muse (`com.facebook.stella`) and Manus (`im.manus.app`) package IDs and all UI labels are unverified guesses. App layouts and accessibility labels change; the included profiles require testing on the user's Android phone and may need correction. The sandbox build cannot validate those apps or Accessibility interactions.

## Scope and limitations

The runner saves each captured screen response as a Markdown stage file in the app-private `filesDir/autopilot/<run>/` directory and a final `FINAL_OUTPUT.md`. Tepeu review stages use the existing local smoke-check gate; they are not calls to a Tepeu AI model, and a smoke check is not a compiler/build result. The Manus stage captures visible reply text. Android accessibility does not grant access to another app's private downloads, so APK/ZIP outputs are not silently extracted or installed. For binary outputs, use the existing agent Export/share, return review, and Finished Product Export flow.

## Verification

`testDebugUnitTest`, `assembleDebug`, and `lintDebug` passed in the sandbox. No physical Android device/emulator or installed agent apps were available, so runtime app-ID, UI-label, background-activity, long-run, and file-return tests remain necessary before relying on unattended work.
