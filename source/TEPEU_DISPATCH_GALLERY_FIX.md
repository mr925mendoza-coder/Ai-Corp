# Tepeu Dispatch and SuperViz Gallery Fix

This v0.5.0 update addresses the two reported Tepeu problems.

## Dispatch controls

The dispatch form now reserves a fixed bottom area for the receiver selection and Dispatch button. The task title, long command text, speech controls, and attachments scroll in their own area above it. The form is height-bounded, and the command field is limited to four visible lines with its own text scrolling. The sheet uses IME padding so the pinned controls can remain reachable while the keyboard is open.

## SuperViz photo access

SuperViz camera capture and Tepeu's photo picker now resolve the private gallery through the same `superVizGalleryDirectory(context)` helper (`filesDir/superviz-gallery`). Tepeu's picker scans the directory on open and offers Refresh/Retry rather than treating a failed scan as an empty gallery. It lists non-empty JPG/JPEG/PNG/WebP files, reports the exact folder path if no images are found or the scan fails, and keeps photos in app-private storage. The selected image is used as the next Tepeu chat vision input and can accompany the next dispatch, as in the prior Tepeu gallery update.

## Verification

The Android debug build succeeded. All 19 existing JVM unit tests passed; lint passed with 24 warnings and 1 hint. No physical-device or emulator test was performed, so the keyboard layout and photo-gallery behavior should still be confirmed on-device. Release identity and checksums are recorded in `TEPEU_DISPATCH_GALLERY_RELEASE_MANIFEST.md`.
