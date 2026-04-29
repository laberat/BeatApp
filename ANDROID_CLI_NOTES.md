# Android CLI 记录

## 1. 结论

Android 官方现在确实提供了新的 `Android CLI`。

它和传统的 `adb`、`sdkmanager`、`avdmanager` 不同，定位更高一层，面向：

- 终端中的 Android 开发流程
- agent-first 工作流
- Android skill 的发现、安装和调用

参考文档：

- <https://developer.android.com/tools/agents/android-cli?hl=zh-cn>
- <https://developer.android.com/tools/agents/android-cli/archive?hl=zh-CN>

## 2. 官方文档中的关键信息

官方文档显示：

- 可使用 `which android` 或 `command -v android` 检查是否已安装
- 可使用 `android update` 更新 CLI
- 可使用 `android init` 为 agent 安装 `android-cli` skill
- 可使用 `android skills list` / `android skills add` 管理 Android skills
- 可使用 `android layout` 获取运行中 Android 应用的布局树

Android CLI 版本说明页面显示：

- 版本 `0.7`
- 发布时间为 `2026-04`
- 当前属于首发版本

## 3. 本机实际情况

本机环境：

- OS: macOS
- CPU 架构: `x86_64`
- 已安装 Android Studio
- 已安装 Android SDK
- `adb` 可用

本次验证结果：

- 本机最初未安装 `android` 命令
- 按官方 macOS 安装脚本执行后，下载得到的是 `arm64` 二进制
- 在本机执行时报错：`Bad CPU type in executable`

## 4. 兼容性判断

根据官方 archive 页面当前公开的下载入口：

- Linux: `linux_x86_64`
- Windows: `windows_x86_64`
- Mac: `darwin_arm64`

因此可以合理推断：

- 当前官方发布页没有提供 macOS `x86_64` 版本下载入口
- 对于这台 Intel Mac，暂时不能直接使用当前版本 Android CLI

这里的“不能直接使用”是基于当前官方公开下载页面推断，不是文档明确写出“不支持 Intel Mac”。

## 5. 对本项目的影响

短期影响：

- 无法在这台机器上直接使用新的 `android` CLI
- 不能在本机演示 `android init` 和 Android skills 安装流程

但这不阻塞项目开发，因为仍可使用：

- Android Studio
- Gradle Wrapper
- `adb`
- 传统 SDK/模拟器工具链

## 6. 项目策略调整

当前阶段改用：

- Android Studio + Gradle Wrapper 作为主要构建入口
- `adb` 作为设备调试入口
- 后续如迁移到 Apple Silicon Mac 或官方发布 `darwin_x86_64` 版本，再接入 Android CLI

## 7. 对学习 Agent/Harness 的影响

不会影响核心学习目标。

因为你真正要掌握的是：

- Agent 的控制循环
- Tool use
- Structured output
- Harness 的回归评测与验证

Android CLI 只是一个更方便的宿主工具，不是 Agent/Harness 的本体。
