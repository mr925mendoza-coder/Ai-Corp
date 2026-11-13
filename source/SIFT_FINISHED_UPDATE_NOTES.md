# AI CORP — Sift and Finished Product Update

## Sift is now actionable

The Sift pipeline station opens a route dialog rather than acting as a static card. Claude's app/credit availability is not queryable by this build, so it exposes the no-Claude fallback as two real app-lane handoffs using the approved source snapshot in `filesDir/project`:

1. Gemini reviews the approved implementation and is instructed to return `sift/gemini-review.md`.
2. After the Gemini return is reviewed and approved into the project workspace, the Sift dialog detects that report and unlocks Muse's final pass. Muse receives the approved source plus Gemini's report and is instructed to return `sift/muse-review.md`.

The UI disables Sift dispatch while another handoff is outstanding, before approved source exists, when Gemini's required report is missing, or after the Muse report marks the fallback complete. A source snapshot is bounded to 20 text/code files and 512 KiB total. Because this build cannot inspect Claude's account/credit state or operate app UIs unattended, it does not claim conditional Claude routing or automatic background dispatch. The two fallback passes still require commander action in Android's share flow and commander approval of each return.

## Finished Product is now an artifact shelf

The former placeholder is replaced with an APK/ZIP shelf. The user can choose APK/ZIP deliverables through Android's document picker; AI CORP copies selected artifacts to app-private persistent storage, lists saved files and sizes, and provides a Share action using FileProvider. No fake item is shown when the shelf is empty. The shelf does not silently install APKs or claim that returned builds were executed.

## Verification and limits

`assembleDebug`, `testDebugUnitTest`, and `lintDebug` succeeded; five local unit tests passed. APK signature and source archive integrity were checked. No physical device/emulator was available, so document-picker behavior, Android share targets, the multi-step Sift round trip, and actual app-side display were not device-validated. This is a debug-signed APK. The Sift flow is assisted/manual at the app boundary, not Level-2 accessibility automation or unattended automation; those capabilities remain future work.
