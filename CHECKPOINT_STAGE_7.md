# 阶段 7 验收：Room 脚手架与迁移准备

这阶段的目标不是让你死记 Room API，而是确认你真的理解“为什么这样迁移”。

## 1. 你需要能解释

1. 为什么这次先加 `AppContainer`，而不是继续让每个 ViewModel 自己 new Repository？
2. 为什么 Room 第一版只建 `projects` 和 `project_canvases`，而不直接拆到单格？
3. 为什么这次用迁移包装器来承接切换，而不是让 UI 感知两套仓库？

## 2. 你需要能动手

1. 自己指出 `ProjectDao`、`BeadStudioDatabase`、`RoomProjectsRepository` 分别负责什么。
2. 自己说明 `ProjectSummary -> ProjectEntity -> ProjectSummary` 的映射链路。
3. 自己说明画布 `cells` 为什么先整体编码成 `cellsJson`。
4. 自己说明 `MigratingProjectsRepository` 在首次访问时做了什么。
5. 自己说明为什么这一步先补 JVM 行为测试，而不是只依赖真机手测。

## 3. 你需要能判断

看到下面这类需求时，能说清该改哪一层：

- “首页要按最近更新时间排序”
- “编辑器要保存最近浏览缩放值”
- “要把旧文件项目导入数据库”
- “要把默认仓库从文件改成 Room”
- “为什么首页还要显示缺少画布 ID 和未迁入 Room ID”

## 4. 最小通过标准

满足下面四条，才算你真的掌握：

- 你能画出 `UI -> ViewModel -> Repository -> Storage` 的链路
- 你能说出为什么切换存储不应该直接改 UI
- 你能解释这次为什么先并行接入 Room
- 你能自己补出一次性导入的大致执行顺序
- 你能说清默认运行时现在为什么已经可以转到 Room
- 你能说明哪些迁移约束已经被单测覆盖
- 你能解释为什么 ID 级核对比单纯数量核对更可靠
