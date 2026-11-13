# Tepeu Command and SuperViz Gallery Update

This update addresses the two requested Tepeu issues without intentionally changing other app behavior.

## Long commands

The dispatch assignment card now scrolls as a unit, so the receiving-agent chips, attachment controls, and Dispatch button remain reachable even for a long Tepeu-generated script or command. The description field is limited to five visible lines; longer text can be scrolled inside the field.

## SuperViz private photos in Tepeu

Tepeu now has a **Choose a SuperViz photo** picker that reads the existing app-private `filesDir/superviz-gallery/` folder. The user explicitly selects one image; the original stays in that folder. The selected photo is sent with Tepeu's next chat message using the existing Gemini vision request path, and the selection is also included with the next Tepeu dispatch assignment. A Remove action clears the selection. No photos are moved into Android's shared Photos/Gallery and no broad storage permission was added.

The picker lists existing SuperViz gallery JPGs (up to the same 300 most-recent-item limit as the gallery). If no image is selected, Tepeu continues using its normal text-only chat flow.

## Verification and scope

The update APK built successfully; all 19 existing JVM unit tests passed; Android lint passed with 23 warnings and 1 hint. No emulator or physical-device runtime test was performed. App code/config changes were limited to `OutboundDispatchCard.kt`, `SchematicCamera.kt`, `TepeuArchitectOffice.kt`, `AiCorpDashboard.kt`, `MainActivity.kt`, and release version metadata in `app/build.gradle.kts`. See `TEPEU_COMMAND_GALLERY_RELEASE_MANIFEST.md` for APK identity, checksum, signing, and build details.
