# iFlow Android 项目

一个基于 iFlow CLI SDK 的 Android 移动客户端应用，用于通过 WebSocket 连接到 iFlow CLI 服务器，实现移动端的 AI 助手交互。

## 📱 项目概述

**iFlow Mobile** 是一个 Android 应用程序，允许用户通过移动设备连接到 iFlow CLI 服务器，与 AI 助手进行交互，执行各种任务和工具调用。

### 主要功能

- ✅ WebSocket 连接到 iFlow CLI 服务器
- 💬 实时消息交互（用户消息、AI 响应）
- 🔧 工具调用管理（批准/拒绝工具执行）
- 📋 任务计划显示
- ⚠️ 错误处理和状态反馈
- 🎨 美观的聊天界面

## 🏗️ 项目结构

```
iflowandriod/
├── app/
│   ├── src/main/
│   │   ├── java/com/iflow/mobile/
│   │   │   ├── MainActivity.kt          # 主界面和核心逻辑
│   │   │   ├── MessageAdapter.kt        # 消息列表适配器
│   │   │   ├── ChatMessage.kt          # 消息数据模型
│   │   │   └── MessageType.kt          # 消息类型枚举
│   │   ├── res/
│   │   │   ├── layout/
│   │   │   │   ├── activity_main.xml   # 主界面布局
│   │   │   │   └── item_message.xml    # 消息项布局
│   │   │   ├── values/
│   │   │   │   ├── strings.xml         # 字符串资源
│   │   │   │   ├── colors.xml          # 颜色资源
│   │   │   │   └── themes.xml          # 主题样式
│   │   │   └── drawable/               # 图形资源
│   │   └── AndroidManifest.xml
│   └── build.gradle.kts                # 应用构建配置
├── iflow_launcher.py                   # 可视化启动器（新增）
├── start_launcher.bat                  # Windows 启动脚本
├── start_launcher.sh                   # Linux/macOS 启动脚本
├── test-websocket.js                   # WebSocket 测试脚本
├── build.gradle.kts                    # 项目构建配置
└── settings.gradle.kts                 # 项目设置
```

## 🚀 快速开始

### 前置要求

#### Android 端
- Android Studio Arctic Fox 或更高版本
- Android SDK API Level 21 (Android 5.0) 或更高
- Kotlin 1.9.20

#### 服务器端
- Node.js 和 npm（用于安装 iFlow CLI）
- Python 3.6+（用于启动器，可选）

### 安装步骤

#### 1. 安装 iFlow CLI

```bash
npm install -g @iflow/cli
```

#### 2. 克隆项目

```bash
git clone <repository-url>
cd iflowandriod
```

#### 3. 打开 Android 项目

使用 Android Studio 打开项目目录，等待 Gradle 同步完成。

#### 4. 构建 Android 应用

在 Android Studio 中：
- 点击 Build > Make Project
- 或在终端运行: `./gradlew build`

## 🎮 使用方法

### 方式一：使用可视化启动器（推荐）

1. **启动 iFlow Launcher**

   Windows:
   ```bash
   start_launcher.bat
   ```
   
   或双击 `start_launcher.bat` 文件

   Linux/macOS:
   ```bash
   chmod +x start_launcher.sh
   ./start_launcher.sh
   ```

2. **配置启动器**
   - 选择工作目录
   - 查看自动检测的局域网 IP
   - 配置端口（默认 8090）
   - 点击"启动 iFlow"

3. **在 Android 应用中连接**
   - 从启动器的"网络信息"区域复制连接地址
   - 在手机上运行 Android 应用
   - 粘贴连接地址
   - 点击"连接"

### 方式二：手动启动

1. **启动 iFlow CLI 服务器**

   ```bash
   cd /your/project/directory
   iflow cli --port 8090
   ```

2. **获取电脑 IP 地址**

   Windows:
   ```bash
   ipconfig
   ```
   
   Linux/macOS:
   ```bash
   ifconfig
   ```

3. **在 Android 应用中输入连接地址**

   格式: `ws://<your-ip>:8090/acp?peer=iflow`
   
   例如: `ws://192.168.1.100:8090/acp?peer=iflow`

## 📦 依赖项

### Android 应用依赖

```kotlin
// iFlow Android SDK
implementation("cn.iflow:iflow-cli-sdk-android:1.0.0")

// WebSocket 支持
implementation("com.squareup.okhttp3:okhttp:4.12.0")

// JSON 解析
implementation("com.google.code.gson:gson:2.10.1")

// 协程
implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

// AndroidX 库
implementation("androidx.core:core-ktx:1.12.0")
implementation("androidx.appcompat:appcompat:1.6.1")
implementation("com.google.android.material:material:1.11.0")
implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
```

## 🔧 配置说明

### Maven 仓库配置

在 `settings.gradle.kts` 中配置 iFlow SDK 仓库：

```kotlin
repositories {
    google()
    mavenCentral()
    maven { url = uri("https://repo.iflow.cn/repository/maven-public/") }
}
```

### 网络权限

在 `AndroidManifest.xml` 中已包含必要权限：

```xml
<uses-permission android:name="android.permission.INTERNET" />
<uses-permission android:name="android.permission.ACCESS_NETWORK_STATE" />
```

### 明文流量支持

为支持 WebSocket (ws://) 连接，已启用明文流量：

```xml
android:usesCleartextTraffic="true"
```

## 💡 功能特性

### 消息类型支持

- **USER** - 用户消息
- **ASSISTANT** - AI 助手响应
- **TOOL_CALL** - 工具调用请求
- **PLAN** - 任务计划
- **TASK_FINISH** - 任务完成
- **ERROR** - 错误消息

### 工具调用管理

应用支持手动批准工具调用：
- 当工具需要确认时，会显示"批准"和"拒绝"按钮
- 可以控制 AI 是否执行特定操作

### 实时消息流

使用协程和 Flow 实现实时消息接收和显示。

## 🐛 故障排除

### 连接失败

1. **检查网络**
   - 确保手机和电脑在同一局域网
   - 检查防火墙设置

2. **验证服务器**
   - 确认 iFlow CLI 服务器正在运行
   - 使用 `test-websocket.js` 测试连接

3. **检查地址**
   - 确认 IP 地址正确
   - 确认端口号正确

### iFlow CLI 找不到

如果启动器提示找不到 iflow 命令：

```bash
# 检查安装
npm list -g @iflow/cli

# 重新安装
npm install -g @iflow/cli
```

## 🧪 测试工具

### WebSocket 测试脚本

```bash
# 安装依赖
npm install

# 运行测试
node test-websocket.js
```

## 📊 项目改进建议

基于当前项目分析，以下是可以改进和加工的方向：

### 已完成 ✅

1. **可视化启动器** - 提供友好的图形界面启动 iFlow CLI
2. **自动 IP 检测** - 自动显示局域网连接地址
3. **完整文档** - README 和使用指南

### 建议改进方向

#### 1. 用户体验优化

- [ ] **连接历史** - 保存最近使用的服务器地址
- [ ] **自动重连** - 连接断开时自动尝试重连
- [ ] **消息持久化** - 保存聊天历史到本地数据库
- [ ] **夜间模式** - 添加深色主题支持
- [ ] **消息搜索** - 在聊天记录中搜索关键词

#### 2. 功能增强

- [ ] **文件传输** - 支持发送和接收文件
- [ ] **语音输入** - 集成语音转文字功能
- [ ] **消息通知** - 后台运行时的推送通知
- [ ] **多会话管理** - 支持多个 iFlow 服务器连接
- [ ] **快捷命令** - 常用命令的快捷按钮

#### 3. 性能优化

- [ ] **消息分页** - 大量消息时的分页加载
- [ ] **图片缓存** - 如果支持图片消息的缓存机制
- [ ] **内存优化** - 长时间运行的内存管理
- [ ] **网络优化** - 断线重连、心跳检测

#### 4. 安全性增强

- [ ] **WSS 支持** - 支持加密的 WebSocket 连接
- [ ] **身份验证** - Token 或密码认证
- [ ] **权限管理** - 更细粒度的工具调用权限控制
- [ ] **数据加密** - 本地数据加密存储

#### 5. 开发体验

- [ ] **单元测试** - 添加核心功能的单元测试
- [ ] **集成测试** - 端到端测试
- [ ] **CI/CD** - 自动化构建和发布流程
- [ ] **错误上报** - 集成崩溃报告工具（如 Firebase Crashlytics）

#### 6. UI/UX 改进

- [ ] **消息气泡** - 更美观的聊天气泡设计
- [ ] **打字动画** - AI 回复时的打字效果
- [ ] **代码高亮** - 消息中代码块的语法高亮
- [ ] **Markdown 支持** - 渲染 Markdown 格式的消息
- [ ] **表情支持** - Emoji 选择器

#### 7. 启动器增强

- [ ] **配置保存** - 保存上次使用的配置
- [ ] **预设配置** - 多个预设配置快速切换
- [ ] **日志导出** - 导出运行日志功能
- [ ] **系统托盘** - 最小化到系统托盘
- [ ] **桌面快捷方式** - 一键创建桌面图标

## 🤝 贡献指南

欢迎贡献代码、报告问题或提出建议！

1. Fork 本仓库
2. 创建特性分支 (`git checkout -b feature/AmazingFeature`)
3. 提交更改 (`git commit -m 'Add some AmazingFeature'`)
4. 推送到分支 (`git push origin feature/AmazingFeature`)
5. 开启 Pull Request

## 📄 许可证

本项目采用 MIT 许可证 - 详见 LICENSE 文件

## 📧 联系方式

如有问题或建议，欢迎通过以下方式联系：

- 提交 Issue
- 发送 Pull Request

## 🙏 致谢

- iFlow CLI 团队
- Android 开发社区
- 所有贡献者

---

**注意**: 本项目仍在开发中，部分功能可能不稳定。欢迎反馈和建议！

