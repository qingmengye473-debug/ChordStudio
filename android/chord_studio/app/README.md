# Android App module

Native Android WebView host for the offline editor in `src/main/assets/index.html`.

- applicationId: `com.chordstudio.app`
- versionName: `0.2.0`
- minSdk: 26 (Android 8.0)
- targetSdk / compileSdk: 35
- Build with JDK 17 and Gradle 8.9 using `:app:assembleDebug`.

The editor currently uses synthesized preview timbres. Sampled instrument libraries and real-device validation remain outstanding.