# Harness 学习路线

## 1. 学习目标

这份文档的目标不是解释一个抽象名词，而是带你真正掌握：

1. 什么是 Harness
2. 它和 Agent、Prompt、Parser 分别是什么关系
3. 当前仓库里 Harness 已经做到哪一步
4. 你接下来怎么学，才算真正掌握

## 2. 先给出一句最短定义

Harness 是围绕 Agent 的“可执行验证外壳”。

它至少负责这几件事：

- 组织输入样例
- 调用生成器
- 检查输出是否过线
- 给出通过 / 失败结果
- 为回归和版本对比提供基线

如果只说得更直白一点：

Harness 不是让模型变强的东西，它是防止你“以为模型变强了”的东西。

## 3. 当前仓库里 Harness 已经实现了什么

当前已经有一条完整但最小的闭环：

`样例 -> Agent -> 输出 -> Harness 校验 -> 通过率`

当前场景是：

- 基于确定性的拼豆作品统计
- 生成“制作准备说明”

当前已经具备：

- 固定输入契约
- 固定输出契约
- 一组默认样例
- 可执行的检查规则
- runner
- 基线通过率
- 产品内入口

这意味着你现在学 Harness，不是在学一个空概念，而是在学一套已经落在代码里的最小系统。

## 4. 你现在该怎么理解 Agent / Harness 分工

当前这条线里，职责分工是：

### 4.1 确定性代码负责什么

- 计算颜色统计
- 提供画布尺寸
- 提供作品名
- 生成结构化输入

### 4.2 Agent 负责什么

- 把统计组织成可读说明
- 写摘要
- 组织步骤
- 生成提醒

### 4.3 Harness 负责什么

- 检查标题和摘要是否为空
- 检查摘要是否锚定作品信息
- 检查步骤数是否合理
- 检查风险提醒数量是否合理
- 检查材料清单是否与确定性真值一致

你要真正建立的脑内边界是：

- Agent 负责“生成”
- Harness 负责“守边界”

## 5. 当前代码地图

建议你按下面顺序看文件。

### 第一组：先看契约

- [ProjectGuideAgentContract.kt](/Users/yiyunchi/codex/app/src/main/java/com/yiyunchi/beadstudio/agent/guide/ProjectGuideAgentContract.kt:1)
- [ProjectGuideInputFactory.kt](/Users/yiyunchi/codex/app/src/main/java/com/yiyunchi/beadstudio/agent/guide/ProjectGuideInputFactory.kt:1)

你先搞清楚：

- 输入长什么样
- 输出长什么样
- 输入里的哪些字段是确定性真值

### 第二组：看 Harness 本体

- [ProjectGuideHarness.kt](/Users/yiyunchi/codex/app/src/main/java/com/yiyunchi/beadstudio/agent/guide/ProjectGuideHarness.kt:1)
- [ProjectGuideHarnessRunner.kt](/Users/yiyunchi/codex/app/src/main/java/com/yiyunchi/beadstudio/agent/guide/ProjectGuideHarnessRunner.kt:1)
- [ProjectGuideHarnessHealth.kt](/Users/yiyunchi/codex/app/src/main/java/com/yiyunchi/beadstudio/agent/guide/ProjectGuideHarnessHealth.kt:1)

你要看懂：

- 单条输出怎么被校验
- 多个样例怎么被批量执行
- 通过率怎么被汇总

### 第三组：看生成器实现

- [RuleBasedProjectGuideAgent.kt](/Users/yiyunchi/codex/app/src/main/java/com/yiyunchi/beadstudio/agent/guide/RuleBasedProjectGuideAgent.kt:1)
- [PromptBasedProjectGuideAgent.kt](/Users/yiyunchi/codex/app/src/main/java/com/yiyunchi/beadstudio/agent/guide/PromptBasedProjectGuideAgent.kt:1)
- [ResilientProjectGuideGenerator.kt](/Users/yiyunchi/codex/app/src/main/java/com/yiyunchi/beadstudio/agent/guide/ResilientProjectGuideGenerator.kt:1)

你要看懂：

- 为什么规则版和提示词版都实现同一个接口
- 为什么失败时要回退
- 为什么 Harness 不依赖某一种具体生成器

### 第四组：看模型适配层

- [ProjectGuidePromptFactory.kt](/Users/yiyunchi/codex/app/src/main/java/com/yiyunchi/beadstudio/agent/guide/ProjectGuidePromptFactory.kt:1)
- [SimulatedPromptGuideTextModelGateway.kt](/Users/yiyunchi/codex/app/src/main/java/com/yiyunchi/beadstudio/agent/guide/SimulatedPromptGuideTextModelGateway.kt:1)
- [UnavailablePromptGuideTextModelGateway.kt](/Users/yiyunchi/codex/app/src/main/java/com/yiyunchi/beadstudio/agent/guide/UnavailablePromptGuideTextModelGateway.kt:1)
- [ProjectGuideStructuredParser.kt](/Users/yiyunchi/codex/app/src/main/java/com/yiyunchi/beadstudio/agent/guide/ProjectGuideStructuredParser.kt:1)

你要看懂：

- PromptFactory、Gateway、Parser、Harness 不是同一层
- Harness 校验的是结构化结果，不是原始模型文本

### 第五组：看测试

- [ProjectGuideHarnessTest.kt](/Users/yiyunchi/codex/app/src/test/java/com/yiyunchi/beadstudio/ProjectGuideHarnessTest.kt:1)
- [ProjectGuideHarnessRunnerTest.kt](/Users/yiyunchi/codex/app/src/test/java/com/yiyunchi/beadstudio/ProjectGuideHarnessRunnerTest.kt:1)
- [ProjectGuideInputFactoryTest.kt](/Users/yiyunchi/codex/app/src/test/java/com/yiyunchi/beadstudio/ProjectGuideInputFactoryTest.kt:1)
- [RuleBasedProjectGuideAgentTest.kt](/Users/yiyunchi/codex/app/src/test/java/com/yiyunchi/beadstudio/RuleBasedProjectGuideAgentTest.kt:1)
- [PromptBasedProjectGuideAgentTest.kt](/Users/yiyunchi/codex/app/src/test/java/com/yiyunchi/beadstudio/PromptBasedProjectGuideAgentTest.kt:1)
- [ResilientProjectGuideGeneratorTest.kt](/Users/yiyunchi/codex/app/src/test/java/com/yiyunchi/beadstudio/ResilientProjectGuideGeneratorTest.kt:1)
- [ProjectGuideHarnessHealthEvaluatorTest.kt](/Users/yiyunchi/codex/app/src/test/java/com/yiyunchi/beadstudio/ProjectGuideHarnessHealthEvaluatorTest.kt:1)

你要看懂：

- 当前 Harness 的基线到底是什么
- 哪些规则已经被测试固定住了

## 6. 推荐学习顺序

### 阶段 A：只理解，不改代码

目标：

- 知道 Harness 是什么
- 能画出当前调用链

你现在需要自己能说出这条链：

`Editor -> InputFactory -> Generator -> Harness -> Health / 结果`

### 阶段 B：开始动手改规则

目标：

- 改一条 Harness 规则
- 同步修测试
- 理解“收紧规则”会影响什么

推荐练习：

1. 把步骤数量规则改得更严格
2. 增加一条摘要必须包含某类信息的规则
3. 看哪些测试会失败

### 阶段 C：开始扩样例集

目标：

- 不是只会写规则
- 还会设计样例

推荐练习：

1. 新增一个“超小作品”样例
2. 新增一个“高颜色数作品”样例
3. 新增一个“空白作品不允许生成说明”的边界样例

### 阶段 D：开始做策略对比

目标：

- 比较不同生成器而不是只跑一个生成器

推荐练习：

1. 对比 `RuleBasedProjectGuideAgent`
2. 对比 `PromptBasedProjectGuideAgent + SimulatedGateway`
3. 比较两者的通过率和失败原因

## 7. 你现在就可以做的 5 个学习任务

1. 读完 `ProjectGuideAgentContract -> ProjectGuideHarness -> ProjectGuideHarnessRunner`
2. 用自己的话解释为什么 Harness 不等于 Prompt
3. 用自己的话解释为什么 Harness 不等于 Parser
4. 自己指出当前哪些字段是“确定性真值”，哪些部分允许 Agent 自由生成
5. 自己解释为什么当前这个场景比“直接让模型决定画布内容”更适合学习

## 8. 当前还缺什么，才算更完整的 Harness 体系

现在还只是“最小 Harness”，离完整体系还差：

- 更系统的样例分层
- 更细的失败类型分类
- 历史结果记录
- 多版本 Prompt / 多策略对比
- 更明确的人工评审入口
- 更长期的回归报告

所以你现在的学习重点不是“完整平台怎么搭”，而是先真的掌握：

- 契约
- 边界
- 样例
- 校验
- 回归

## 9. 阶段性验收

如果你真的掌握了当前这条 Harness 线，你应该能自己回答：

1. 当前 Harness 校验的是哪一层输出？
2. 为什么材料清单必须由确定性统计兜底？
3. 为什么 PromptFactory、Gateway、Parser、Harness 必须拆开？
4. 为什么先做最小 Harness，比先接真实模型更重要？
5. 当前 runner 的通过率能说明什么，不能说明什么？

## 10. 对应背景文档

- [HARNESS_MINIMAL.md](/Users/yiyunchi/codex/HARNESS_MINIMAL.md:1)
- [AGENT_GUIDE_SCENARIO.md](/Users/yiyunchi/codex/AGENT_GUIDE_SCENARIO.md:1)
- [MODEL_ADAPTER_LAYER.md](/Users/yiyunchi/codex/MODEL_ADAPTER_LAYER.md:1)
- [GUIDE_GATEWAY_CONFIG.md](/Users/yiyunchi/codex/GUIDE_GATEWAY_CONFIG.md:1)
