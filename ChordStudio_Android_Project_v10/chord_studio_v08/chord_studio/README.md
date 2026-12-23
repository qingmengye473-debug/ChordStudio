# Chord Studio v0.9
Android WebView project source; bundled editor is `app/src/main/assets/index.html`.

## v0.9
- Offline stereo WAV mixdown at 44.1 kHz / 16-bit PCM.
- Mixdown respects track mute, solo, volume, BPM, note pitch, duration and velocity.
- MIDI and JSON export remain available.

## Build
Open this project folder in Android Studio, sync Gradle, then Build > Build Bundle(s) / APK(s) > Build APK(s).

This is source code, not a compiled APK. The WAV renderer uses synthesized preview timbres, not high-quality sampled instruments. Test on an Android device before release.
