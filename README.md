# 和弦工作室（Chord Studio）

Android 编曲软件项目。当前仓库同时保存交互式网页预览和 Android 工程源码。

## Android 工程

工程目录：[`android/chord_studio`](android/chord_studio)

- Android 原生 WebView 外壳，应用名「和弦工作室」
- 离线编辑器资源位于 `app/src/main/assets/index.html`
- minSdk 26（Android 8.0），compileSdk/targetSdk 35
- JDK 17、Gradle 8.9、Android Gradle Plugin 8.7.3
- 通过 GitHub Actions 自动构建 Debug APK；构建成功后上传 Actions Artifact，并附加到对应 GitHub Release。

## 当前编辑器原型能力

- 和弦与音符编排、BPM 设置
- 多轨编辑与混音控制
- MIDI / JSON 项目导出
- WAV 合成导出（44.1 kHz / 16-bit PCM）

## 当前限制

- 当前音色是合成试听音色，不是高质量采样乐器库。
- 尚需在真实 Android 设备上验证触控、音频播放、WAV 导出和长时间运行稳定性。
- GitHub Actions 首次构建完成前，不应把 APK 视为已生成；请在仓库的 Actions 或 Releases 页面查看实际构建结果。

网页预览：[ChordStudio_Preview_v10.html](ChordStudio_Preview_v10.html)
