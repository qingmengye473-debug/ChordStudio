# 和弦工作室 Android 工程

这是 Android 原生 WebView 外壳与离线编辑器源码，不是已编译 APK。

## 工程内容
- 原生入口：`app/src/main/java/com/chordstudio/app/MainActivity.java`
- 离线编辑器：`app/src/main/assets/index.html`
- 应用图标：`app/src/main/res/`
- Android Gradle Plugin 8.7.3；Gradle 8.9；JDK 17；compileSdk 35；minSdk 26。

## 构建 APK
仓库配置了 GitHub Actions：推送到 main 后自动执行 `:app:assembleDebug`，构建成功后将 APK 上传为 Actions Artifact，并附加到 GitHub Release。

本地也可用 Android Studio 打开本目录，使用 JDK 17 / Gradle 8.9 构建。APK 输出位置：`app/build/outputs/apk/debug/app-debug.apk`。

## 当前功能与限制
编辑器原型包含和弦/音符编排、BPM、轨道混音、MIDI/JSON 导出和 WAV 合成导出。音色为合成试听音色，并非高质量采样音源库。仍需真实 Android 设备验证触控、音频播放、文件导出和稳定性。