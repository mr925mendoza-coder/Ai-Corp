# AI Corp v0.7.1 — PonyX return-leg upgrade

## Implemented

- Added a request-scoped `PonyXReturnLeg` controller. It does nothing until a routing slip explicitly starts a pickup request.
- Added accessibility-tree control discovery using exact and contains label matching.
- Added node `ACTION_CLICK` first, then a tap at the node's own reported bounds as fallback.
- Added an optional Android 30+ screenshot resolver path for controls that expose no usable accessibility node. The caller supplies the visual target resolver; PonyX does not invent a destination.
- Added `FileObserver` monitoring of the requested return directory and exact filename matching.
- Added post-action verification: a click/gesture is not reported as pickup until the named, non-empty file is found on disk.
- Updated the accessibility service to forward live events and expose screenshot/tap helpers.
- Updated existing Autopilot stages to reacquire the live service binding after possible Android unbind/rebind events.

## Release identity

- Application ID: `com.aicorp.studio`
- Version name: `0.7.1-pony-x-return-leg`
- Version code: `8`
- Build variant: `debug`

## Verification

The final source was built with the supplied SDK pack after its SHA-256 manifest passed. The command was:

```text
bash ./gradlew --no-daemon clean testDebugUnitTest lintDebug assembleDebug
```

Result: `BUILD SUCCESSFUL`.

Physical-device and emulator runtime behavior were not available in this sandbox. Android Accessibility enablement, screenshot capture, app-specific labels, and the visual resolver remain device/runtime-dependent and must be tested on the target phone.
