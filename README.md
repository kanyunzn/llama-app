Llama 安卓客户端
================

基于 Kotlin + Jetpack Compose 的原生 Android 应用，连接到你的 llama.cpp 服务器。

## 功能

- **服务器连接**: 首次启动时输入 llama.cpp 地址，支持一键测试连接
- **原生聊天**: 完整的对话界面，消息气泡、Markdown 渲染、代码高亮
- **对话管理**: 边栏切换对话、新建对话
- **模型切换**: 支持多模型选择
- **流畅体验**: 输入框自适应、消息滚动、Material 3 设计

## 如何构建

1. 用 Android Studio 打开 `llama-app` 目录
2. 等待 Gradle 同步完成
3. `Build → Build APK`

或在终端：
```bash
cd llama-app
./gradlew assembleDebug
```

APK 输出位置：`app/build/outputs/apk/debug/app-debug.apk`

## 如何使用

1. 安装 APK 到手机
2. 打开 App，输入你的 llama.cpp 服务器地址（如 `http://192.168.3.44:8035`）
3. 点击「连接服务器」，验证成功后自动进入聊天界面
4. 开始对话！

## 架构

- **Kotlin + Jetpack Compose**: 原生 Android UI
- **OkHttp**: 网络请求，连接 llama.cpp OpenAI 兼容 API
- **Material 3**: Google 最新设计语言
- **MVVM**: 清晰的架构分离
- **DataStore**: 本地设置持久化
