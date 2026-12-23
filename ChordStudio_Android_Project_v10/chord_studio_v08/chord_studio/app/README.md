# Chord Studio v1.0
Android WebView project source. Main editor: `app/src/main/assets/index.html`.

## v1.0 additions
- Per-track stereo pan controls (left/center/right) in the multitrack mixer.
- Master output level control.
- Optional peak normalization for WAV export.
- Track pan values are stored with track data when exported as project JSON.

## Build and limitations
Open this project in Android Studio, sync Gradle, then Build > Build Bundle(s) / APK(s) > Build APK(s).
This is source code, not a compiled APK. Audio is still synthesized; this version does not yet include recorded instrument sample libraries. Verify WAV export and mixer behavior on the target Android WebView before release.
