# Workflow Correction — Tepeu Dispatch, Imports, and Finished Product Export

Tepeu's original general dispatch action remains a general assignment flow. It opens the existing dispatch form with editable title and instructions; the receiving-agent selector offers ChatGPT, Claude, Muse, Gemini, and Manus. Tepeu also has a separate **Import files from phone** action. Imported files are copied to app-private storage and attached to Tepeu's next assignment.

The Finished Product field has exactly one user-facing action button: **Export**. It remains enabled at all times. With one APK or ZIP on the shelf, pressing it opens Android's save-document picker immediately. With multiple artifacts, it first asks which item to export, then opens the phone-folder save flow. If the shelf is empty, pressing Export gives a clear message that there is currently nothing to export; it is not disabled. APK/ZIP files committed through the existing handoff review flow continue to be placed on the shelf. No PonyX pickup or per-file share/export buttons are shown in the field.

Verification: `testDebugUnitTest`, `assembleDebug`, and `lintDebug` passed. The APK is debug-signed. No physical device or emulator was available for interactive picker testing.


## Tepeu chat text and dispatch context

The Tepeu conversation log is selectable so Android's text-selection toolbar can copy a chosen span or select all within a message. A **Copy all chat** action copies the full visible transcript. Tepeu's dispatch button passes the latest user request and Tepeu response into the dispatch title/description fields; those fields remain editable before sending to the selected agent. The dashboard's separate Prepare Next action remains an independent blank-assignment flow.
