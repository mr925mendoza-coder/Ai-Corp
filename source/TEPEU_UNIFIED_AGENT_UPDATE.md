# AI Corp v0.7.0 — Unified Tepeu Agent

## What changed

Tepeu is now the single in-app identity for Architect chat, SuperViz camera/vision, PonyX courier/mailroom, and the existing on-device Autopilot/screen-control role. The dashboard no longer presents SuperViz and PonyX as separate agent cards; those capabilities are opened from Tepeu's office. The receiving AI stations and their existing handoff workflow remain separate.

Tepeu chat and live-camera questions use one canonical persona prompt and one app-private conversation store. The store persists the session ID, a bounded conversation history, selected private-gallery photo reference, current task context, last dispatched task, and task-matched return status. It is stored under Android's app-private `noBackupFilesDir`; it is not copied into Android backups. Dispatch envelopes carry the Tepeu mission ID and a session context reference. The existing return/file-safety review remains authoritative: a notification alone never marks work collected or integrated, and return status is tied to the matching task.

The camera retains SuperViz behavior: Tepeu can use a recent sampled live-preview frame when asked, or inspect a snapped photo saved in AI Corp's private gallery. Live preview is not sent as continuous video. Camera and microphone access are requested separately. Camera exchanges join the same Tepeu history.

The existing Autopilot is presented as Tepeu's screen-control capability. It still requires the user to enable AI Corp Autopilot in Android Accessibility settings and runs one allowlisted agent app at a time. It uses accessibility-tree actions for labeled controls; if a labeled node exposes screen bounds but no click action, a short tap at those reported bounds may be used, followed by a fresh screen read/verification. The user can stop a run. The existing Tepeu context can be explicitly inserted into an Autopilot task; it is not silently added to other apps' prompts.

## Known limitation

This release does **not** add screenshot-based coordinate targeting or visual recovery for unlabeled controls. Secure screens, some file/share pickers, and controls not exposed by Android's accessibility tree may still require manual interaction. This limit is disclosed in the Autopilot panel; no screenshot-capture service or screen-sharing permission was added.

## Verification and install

- Version: `0.7.0-tepeu-unified-agent` (version code 7)
- Application ID: `com.aicorp.studio`
- Android unit tests: 21 passed; 0 failures/errors/skips
- Android lint: completed successfully (24 warnings and 1 hint)
- Debug APK signature: matches the previously delivered v0.6.0 debug APK, allowing an in-place upgrade over that build
- Physical-device installation and runtime camera/accessibility behavior were not tested in this build environment

This is a debug APK, not a Play Store release. Camera/microphone access requires runtime permission; screen control requires the user to enable Android Accessibility for AI Corp.
