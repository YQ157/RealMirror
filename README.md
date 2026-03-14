# RealMirror

RealMirror 是一个基于 CameraX 的 Android 前置摄像头预览示例项目，目标是用尽可能小而清晰的实现，验证并切换前摄预览的镜像显示效果。

在 Android 设备上，前置摄像头预览是否默认镜像并不完全统一，不同厂商、不同硬件、不同系统版本都可能存在差异。本项目围绕这个实际问题，提供了一套可直接运行、便于二次开发的参考实现，用于：

- 打开前置摄像头实时预览
- 默认以“非镜像”作为目标预览状态
- 在“镜像 / 非镜像”之间实时切换
- 随设备方向变化同步更新预览旋转

这个仓库适合作为：

- CameraX 前摄预览行为验证样例
- 自拍镜像切换功能的基础工程
- 相机类产品原型、实验项目或教学示例

## 项目信息

- 应用名称：`RealMirror`
- 工程名称：`FrontCameraPreview`
- 包名：`com.example.frontcamerapreview`
- 开发语言：Kotlin
- UI 方案：XML + ViewBinding
- 相机方案：CameraX + `PreviewView`
- `minSdk`：21
- `targetSdk`：34
- `compileSdk`：34

## 核心特性

### 前置摄像头预览

项目通过 CameraX 的 `ProcessCameraProvider` 绑定前置摄像头，并使用 `PreviewView` 展示实时画面。

### 镜像状态一键切换

底部按钮可在以下两种预览状态之间切换：

- `Non-mirrored`：非镜像，接近他人看到的真实方向
- `Mirrored`：镜像，接近自拍应用中常见的预览体验

界面会同步显示当前状态文本，并在相机权限未授权前禁用切换按钮，避免无效交互。

### 运行时权限处理

应用在运行时请求 `android.permission.CAMERA` 权限。若权限被拒绝，应用不会启动预览，并会给出失败提示。

### 方向变化感知

项目通过 `OrientationEventListener` 监听设备方向变化，并动态更新预览目标旋转角度，保证横竖屏切换时预览行为更稳定。

### 默认镜像假设与用户目标状态解耦

不同 Android 设备对前摄预览的默认行为并不一致。为避免把“设备默认行为”和“用户想要的显示状态”混在一起，项目在逻辑上将两者明确拆开：

- 设备默认预览是否镜像
- 用户当前希望看到的预览状态

这一逻辑集中在 [MainActivity.kt](F:/YWQ/Androidfiles/Mirror/app/src/main/java/com/example/frontcamerapreview/MainActivity.kt) 中的 `assumeFrontPreviewMirroredByDefault` 变量，便于按设备特性做进一步适配。

## 技术栈

- Android Gradle Plugin `8.5.2`
- Kotlin `1.9.24`
- Gradle Wrapper `8.7`
- AndroidX AppCompat `1.7.0`
- AndroidX Activity KTX `1.9.2`
- ConstraintLayout `2.1.4`
- Material Components `1.12.0`
- CameraX `1.3.4`

## 目录结构

```text
FrontCameraPreview/
|-- app/
|   |-- src/main/
|   |   |-- java/com/example/frontcamerapreview/MainActivity.kt
|   |   |-- res/layout/activity_main.xml
|   |   |-- res/values/
|   |   `-- AndroidManifest.xml
|   |-- build.gradle.kts
|   `-- proguard-rules.pro
|-- gradle/wrapper/
|-- build.gradle.kts
|-- gradle.properties
|-- settings.gradle.kts
|-- gradlew
`-- gradlew.bat
```

核心文件说明：

- [MainActivity.kt](F:/YWQ/Androidfiles/Mirror/app/src/main/java/com/example/frontcamerapreview/MainActivity.kt)：权限处理、前摄绑定、镜像切换、方向更新的核心逻辑
- [activity_main.xml](F:/YWQ/Androidfiles/Mirror/app/src/main/res/layout/activity_main.xml)：预览界面与底部控制区布局
- [AndroidManifest.xml](F:/YWQ/Androidfiles/Mirror/app/src/main/AndroidManifest.xml)：权限声明与应用入口配置
- [app/build.gradle.kts](F:/YWQ/Androidfiles/Mirror/app/build.gradle.kts)：模块构建配置与 CameraX 依赖

## 环境要求

推荐开发环境如下：

- Android Studio Hedgehog 或更高版本
- JDK 17
- Android SDK Platform 34
- 具备前置摄像头的 Android 真机

虽然模拟器可用于基础验证，但由于前摄镜像行为与厂商实现关系较大，更建议在真实设备上测试。

## 快速开始

### 在 Android Studio 中运行

1. 使用 Android Studio 打开项目目录 `F:\YWQ\Androidfiles\Mirror`。
2. 等待 Gradle Sync 完成。
3. 确认 `local.properties` 指向有效的 Android SDK 路径。
4. 连接真机或启动模拟器。
5. 运行 `app` 模块。

### 命令行构建

Windows：

```powershell
.\gradlew.bat assembleDebug
```

macOS / Linux：

```bash
./gradlew assembleDebug
```

默认生成的调试包路径：

```text
app/build/outputs/apk/debug/app-debug.apk
```

## 运行行为说明

### 启动流程

1. 启动应用。
2. 首次运行时授予相机权限。
3. 应用绑定前置摄像头并显示实时预览。
4. 默认目标状态为 `Non-mirrored`。
5. 点击底部按钮可在镜像与非镜像之间切换。

### 镜像实现方式

本项目通过修改 `PreviewView.scaleX` 来控制预览是否水平翻转：

- `scaleX = -1f`：水平翻转预览
- `scaleX = 1f`：保持当前方向不翻转

这种实现方式简单直接，适合仅做“预览层显示切换”的场景。如果后续要引入拍照、录制、导出等能力，则需要进一步梳理“预览效果”和“最终输出内容”的关系。

## 实现细节

### CameraX 绑定方式

当前项目仅创建并绑定了 `Preview` use case，特点如下：

- 通过 `bindToLifecycle(...)` 实现生命周期感知
- 固定使用前置摄像头
- 仅覆盖预览场景，不包含拍照或录像能力

### UI 设计

界面结构保持了最小可验证原则：

- 全屏 `PreviewView`
- 底部居中的控制面板
- 当前状态文本
- 单个切换按钮

这样的设计便于快速观察镜像效果，也方便后续把逻辑嵌入到更完整的相机产品中。

### 异常处理

目前主要覆盖以下异常情况：

- 相机权限被拒绝
- 设备无前置摄像头
- 相机启动失败

示例项目采用 `Toast` 进行轻量提示，以保持代码结构简洁。

## 二次开发建议

如果你准备把这个项目扩展为业务工程，优先建议从以下方向入手：

- 调整 `assumeFrontPreviewMirroredByDefault`，适配目标设备的默认行为
- 增加拍照或录像 use case
- 将 `Toast` 提示改为更完整的页面状态反馈
- 持久化保存用户上一次选择的镜像状态
- 为不同品牌或机型加入更细致的镜像校准逻辑

## 已知限制

- 当前项目只处理“预览显示”，不处理拍照和录像输出。
- 镜像逻辑建立在“设备默认行为假设”之上，部分设备可能仍需单独调校。
- 当前 UI 更偏向验证和演示，不是完整的生产级相机交互方案。

## Git 提交说明

仓库已整理好适用于 Android Studio / Gradle 工程的 `.gitignore`，会自动忽略以下内容：

- 本地 SDK 配置，如 `local.properties`
- IDE 元数据，如 `.idea/`
- Gradle 缓存与模块构建产物
- 生成的 `APK` / `AAB`
- 常见签名文件，如 `*.jks`、`*.keystore`

这样在上传 Git 仓库时，可以更稳定地保留源码与必要构建文件，同时避免把本地环境信息和构建垃圾文件一并提交。

## License

本项目采用 MIT License。详见 [LICENSE](F:/YWQ/Androidfiles/Mirror/LICENSE)。
