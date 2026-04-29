# 最小 Harness 说明

当前仓库里的第一个 Harness 在 `ProjectGuideHarness`。

它不是模型调用器，而是一个“输出检查器”。

现在这套最小 Harness 已经继续往前走了一步，新增了：

- `ProjectGuideHarnessRunner`
- 默认样例集
- 批量运行报告
- 首页可见的 Harness 基线通过率摘要

## 它做什么

给定：

- 一个确定性的 `ProjectGuideAgentInput`
- 一个待评估的 `ProjectGuideAgentOutput`

它会判断这份输出是否过线。

如果使用 `ProjectGuideHarnessRunner`，它还会：

- 逐条跑多个样例
- 统计总案例数 / 通过数 / 失败数
- 返回每条样例的失败原因

## 为什么这就是 Harness

因为它已经具备了 Harness 最小闭环的三个关键点：

1. 有固定输入样例
2. 有机器可执行的检查规则
3. 有通过 / 不通过结果

后面如果接真正的大模型 API，只需要把模型输出接到这套检查器前面，就能形成：

`样例 -> Agent -> 输出 -> Harness 校验 -> 结果记录`

## 你现在应该学会什么

1. Harness 不一定一开始就很复杂
2. 先把“规则可执行”做出来，比先接模型更重要
3. 先用确定性约束守住边界，再逐步增加更软性的评分标准
