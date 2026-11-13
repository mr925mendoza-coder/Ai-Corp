# Executive Autopilot implementation

## Scope

This update builds on the existing AI Corp handoff and notification architecture. It applies to the Tepeu architect and PonyX courier lanes only. The camera lane was not modified and is not part of the Autopilot state machine.

## Changes

- Added `capture/pipeline/WorkflowState.kt` with the ordered multi-pass `WorkflowStage` state machine from `INITIATE` through `FINISHED_SHELF`.
- Added validation-aware transitions through the existing `HandoffValidationGate`. Tepeu review stages hold a payload when smoke-check issues are reported; the implementation does not claim that a smoke check is a compiler or build.
- Connected `PonyXNotificationListenerService` to the state machine. A supported completion notification starts or advances an Autopilot session only when a local project artifact is available. If no artifact is present, the UI remains explicit that export/share is still required.
- Added the current Autopilot stage and session ID to the PonyX mailroom dashboard.
- Replaced Tepeu’s `ACTION_RECOGNIZE_SPEECH` external activity launch with Android’s in-app `SpeechRecognizer`. Partial results are placed into the visible message field while the chat log remains on screen; the camera feature was not changed.
- Added unit tests for the stage sequence, successful advancement, and Tepeu review holds.

## Verification

The project’s Gradle test task was attempted. It could not reach compilation because the execution environment has no Android SDK configured (`ANDROID_HOME`/`ANDROID_SDK_ROOT` are unset and no `local.properties` exists). No APK was generated from this update, and no build success is claimed.
