# Tepeu Dispatch: Add SuperViz Gallery Photos

The Tepeu dispatch sheet now includes **Add from SuperViz photo gallery**. It opens the same app-private gallery used by SuperViz, supports selecting multiple saved photos, and includes those selections with the dispatched assignment. Any photo Tepeu already carried into the form remains attached, and duplicates are removed by file path. A schematic photo can still be captured separately.

Tepeu's chat picker remains single-photo. Both picker entry points use the existing shared gallery directory helper; photos remain in AI Corp's private app storage and are not exported to Android's shared Photos/Gallery.

The v0.6.0 debug APK was built successfully; all 19 JVM unit tests passed, and lint passed with 24 warnings and 1 hint. The signer matches v0.5.0. No emulator or physical-device testing was performed. See `TEPEU_DISPATCH_SUPERVIZ_PHOTOS_RELEASE_MANIFEST.md` for artifact identity and checksums.
