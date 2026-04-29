# 项目状态

## 当前阶段

阶段 7：稳定 MVP 准备期

## 已完成

- 创建总路线图 `ROADMAP.md`
- 创建默认自主执行规则 `EXECUTION_MODE.md`
- 创建产品需求文档初稿 `PRD.md`
- 创建 Android CLI 兼容性记录 `ANDROID_CLI_NOTES.md`
- 创建工程骨架设计文档 `ARCHITECTURE.md`
- 创建核心技术方案文档 `TECHNICAL_SOLUTION.md`
- 创建编辑器 MVP 设计文档 `EDITOR_MVP_DESIGN.md`
- 创建图片导入预备文档 `IMAGE_IMPORT_PREP.md`
- 创建项目总览面板 `PROJECT_DASHBOARD.md`
- 创建 Room 迁移方案文档 `ROOM_MIGRATION_PLAN.md`
- 创建第一个 Agent 场景文档 `AGENT_GUIDE_SCENARIO.md`
- 创建最小 Harness 文档 `HARNESS_MINIMAL.md`
- 创建模型适配层文档 `MODEL_ADAPTER_LAYER.md`
- 创建 Guide 网关配置文档 `GUIDE_GATEWAY_CONFIG.md`
- 创建迁移验证手册 `MIGRATION_VALIDATION_RUNBOOK.md`
- 搭建可构建的 Android Compose 工程
- 接入 Room 第一版依赖、Database、Dao 和并行 Repository 脚手架
- 建立 `AppContainer`，统一 ViewModel 获取 Repository 的入口
- 建立 `MigratingProjectsRepository`，支持旧文件数据首次导入后转到 Room
- 为迁移路径补充本地行为测试，覆盖“空库导入 / 非空跳过 / 并发首次访问只导一次 / 后续统一走 Room”
- 建立第一个 Agent/Harness 最小闭环：制作准备说明输入工厂、输出契约与可执行 Harness
- 支持编辑器内生成本地规则版“制作准备说明”，并在生成后经过 Harness 校验
- 支持用默认样例集批量运行 Project Guide Harness runner
- 建立 prompt factory / model gateway / parser 形式的真实模型适配层
- 支持首页直接展示存储迁移状态和 Agent 当前模式，便于手工验证
- 当前产品默认 Guide 生成器已切到提示词模拟版，真实演练 prompt/gateway/parser/harness 链路
- 支持迁移审计状态判定，并将审计摘要显示到首页
- 支持首页显示迁移核对明细和最近检查时间
- 支持迁移审计按项目 ID 核对旧数据与 Room 一致性，并指出缺画布或漏迁项目
- 支持首页显示 Harness 默认样例的基线通过率
- 支持通过 BuildConfig/Gradle 属性切换 Guide 网关模式与模型占位配置
- 支持首页显示真实模型接入是否就绪
- 支持首页在项目列表加载失败时保留当前列表并显示降级提示
- 支持首页在 Harness 自检失败时回退到可读的降级状态文案
- 支持首页的创建/删除操作走失败可恢复路径，而不是直接让异常打断界面
- 支持编辑器在作品不存在或加载失败时进入明确的降级状态，而不是继续假装可编辑
- 支持编辑器对自动保存失败和说明生成失败给出可恢复提示
- 完成内存态“新建作品”最小闭环
- 完成 `ViewModel + Repository + 文件持久化` 首页链路
- 支持新建作品后持久化到本地文件
- 支持删除作品并同步更新 UI
- 打通首页到编辑器的最小路由
- 实现网格画布、默认调色板和颜色统计
- 支持点击和拖动连续上色
- 支持撤销/重做
- 支持画布上色后写回本地文件
- 支持一键清空画布
- 支持根据画布内容自动回写作品状态 `待编辑/可制作`
- 支持返回首页后继续看到更新后的作品时间
- 支持编辑器导出 PNG 到本地图片目录
- 支持编辑器在绘制模式和移动模式之间切换，并提供缩放/平移第一版
- 实现图片导入的纯算法核心：缩采样、色板映射、颜色统计
- 打通图片导入最小流程：选图、预览、生成草稿、进入编辑器
- 支持导入页颜色数量限制和网格结果预览
- 支持图片导入根据当前图像自适应选择受限色板子集
- 支持图片导入使用更接近人眼感知的颜色距离匹配
- 支持图片导入在平滑映射和抖动映射之间切换
- 支持导入页显示实际用色数、色板摘要、裁剪摘要和映射模式说明
- 支持导入页预告默认作品名规则
- 支持编辑器显示更明确的自动保存与画布状态提示
- 支持编辑器直接显示当前总颗粒数和视图模式摘要
- 支持首页用更产品化的状态摘要、下一步提示和项目卡片动作文案
- 支持首页整卡打开作品和删除前确认
- 支持新建作品弹窗显示默认命名规则和尺寸建议
- 通过 `assembleDebug`
- 通过 `testDebugUnitTest`
- 创建阶段验收文档 `CHECKPOINT_STAGE_1_2.md`
- 创建阶段验收文档 `CHECKPOINT_STAGE_3.md`
- 创建阶段验收文档 `CHECKPOINT_STAGE_4.md`
- 创建阶段验收文档 `CHECKPOINT_STAGE_5.md`
- 创建阶段验收文档 `CHECKPOINT_STAGE_6.md`

## 当前默认假设

- 平台优先级：Android only
- 技术栈默认：Kotlin + Jetpack Compose + Room + DataStore
- 项目策略：先做单模块最小闭环，再考虑拆模块
- 优先级：产品闭环 > 花哨能力 > Agent 接入
- Agent 接入时机：编辑器 MVP 与图片导入功能稳定之后

## 当前风险

- 还没有用户视觉稿和品牌方向
- 还没有最终确定拼豆色板规范
- 当前机器无法直接运行官方 Android CLI 的 macOS 版本
- 编辑器和导入页已经完成一轮状态提示收口，但仍可继续优化细节文案和手势体验
- 当前存储仍是文件方案，接下来需要正式推进 Room 迁移而不是继续拖延
- Room 脚手架和迁移路径已完成第一版，并已有本地行为测试与 ID 级审计，但仍缺少真实旧数据验证与迁移收尾
- 首页和编辑器关键链路已完成一轮失败隔离，但仍缺少真机层面的迁移与异常回归
- 图片导入当前已支持自适应限色、基础感知距离和抖动，但仍缺少更复杂量化策略
- 第一个 Agent 场景已接入产品入口，但还没有接入真实模型调用
- 真实模型适配层已经就位，但尚未接入实际网络模型和密钥配置

## 下一步执行

1. 做 Room 迁移后的真实数据验证和迁移收尾
2. 再做一轮稳定性回归，优先覆盖首页首屏、迁移提示、编辑器自动保存和 Guide 说明生成
3. 在需要时把 GuideTextModelGateway 接到真实模型调用

## 暂无阻塞

目前不需要你提供额外信息，可以继续自主推进。
