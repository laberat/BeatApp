# 工程骨架设计

## 1. 当前目标

先建立一个最小可运行的 Android 项目，满足：

- 可以在 Android Studio 打开
- 可以通过 Gradle Wrapper 构建
- 有一个首页
- 有“新建作品”的最小交互入口
- 为后续编辑器、数据层、Agent/Harness 扩展预留结构

## 2. 第一版结构

第一版先使用单模块，避免过早模块化。

目录规划：

- `app`
- `app/src/main/java/com/yiyunchi/beadstudio`
- `app/src/main/java/com/yiyunchi/beadstudio/ui/home`
- `app/src/main/java/com/yiyunchi/beadstudio/ui/theme`
- `app/src/test`
- `app/src/androidTest`

## 3. 技术选择

- Kotlin
- Jetpack Compose
- Material 3
- 暂不接入 Room、DI、导航库以降低首版复杂度

后续再逐步加入：

- Room
- ViewModel
- Navigation Compose
- DataStore

## 4. 第一版页面

### HomeScreen

职责：

- 展示 App 名称与阶段说明
- 展示作品入口占位
- 提供“新建作品”按钮

### CreateProjectCard

职责：

- 展示新建作品的最小交互占位
- 为后续接入真正的新建流程预留入口

## 5. 代码组织原则

- UI 先保持简单、明确
- 不提前抽象复杂状态层
- 先保证可运行，再逐步演化到 ViewModel + Repository
- 每次新增能力都带最小测试或验收手段

## 6. 下一次演进

在当前骨架跑通后，优先增加：

1. 作品列表模型
2. 新建作品表单
3. 内存态保存
4. 再进入本地持久化
