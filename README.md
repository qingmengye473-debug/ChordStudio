# Chord Studio（和弦工作室）

Android 音乐编曲编辑器原型。项目目标是提供深色多轨编辑界面、和弦选择与自定义、音符时值编辑、BPM 控制，以及多乐器试听与导出能力。

## 当前仓库内容

- [ChordStudio_Preview_v10.html](./ChordStudio_Preview_v10.html)：v10 网页预览文件。
- Android 工程源码 ZIP：尚未上传；请见下方说明。

## Android 工程当前状态

本项目 Android 外壳使用原生 Android WebView 加载本地编辑器页面。工程配置目前使用 Android Gradle Plugin 8.7.3、compileSdk 35、minSdk 26。当前源码包是工程原型，不是可直接安装的 APK。

已知限制：
- 尚未在此仓库中提供经过验证的 APK 构建产物。
- 工程未附带 Gradle Wrapper；需要 Android Studio/本机 Gradle 环境。
- 音色为合成试听音色，不等同于高质量采样乐器库。
- 发布前仍需在真实 Android 设备上测试编辑、播放、导出和生命周期行为。

## 上传 Android 源码包

待上传文件名：`ChordStudio_Android_Project_v10.zip`。

在 GitHub 仓库首页选择 **Add file → Upload files**，选择该 ZIP，提交到 `main` 分支即可。上传后建议保留原文件名，便于校验与后续版本追踪。

## 预览

在线查看：[Chord Studio v10 HTML Preview](./ChordStudio_Preview_v10.html)
