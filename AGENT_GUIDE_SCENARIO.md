# 第一个 Agent 场景：制作准备说明

## 为什么选它

这个场景满足 4 个条件：

- 对用户有价值
- 不碰核心绘制真值
- 输入是确定性的
- 输出天然适合做 Harness 验证

它不是让 Agent 决定“画什么”，而是让 Agent 基于已经确定的作品统计，生成更好懂的制作准备说明。

## 输入

`ProjectGuideAgentInput`：

- 作品名
- 画布尺寸
- 已填格数
- 总格数
- 各颜色材料统计

这些数据都来自确定性代码，而不是模型猜测。

## 输出

`ProjectGuideAgentOutput`：

- 标题
- 摘要
- 材料清单
- 制作步骤
- 风险提醒

## 这个场景里的边界

Agent 负责：

- 生成可读说明
- 组织步骤顺序
- 把统计翻译成人话

Agent 不负责：

- 计算颜色数量
- 判断材料真值
- 修改画布数据

## Harness 怎么验证

当前 Harness 至少验证：

- 标题和摘要不能为空
- 摘要要锚定作品名或画布尺寸
- 步骤数必须在合理范围
- 风险提醒不能太多
- 材料清单必须和确定性统计完全一致

这就是典型的 Agent/Harness 分工：

- Agent 负责“生成”
- Harness 负责“守边界”

当前仓库里还补了默认样例集和 runner，所以这条线已经可以做：

`多个样例 -> 本地 Agent -> Harness -> 通过率报告`

另外，模型适配层已经单独拆出：

- `ProjectGuidePromptFactory`
- `GuideTextModelGateway`
- `PromptBasedProjectGuideAgent`
- `ProjectGuideStructuredParser`

说明见 [MODEL_ADAPTER_LAYER.md](/Users/yiyunchi/codex/MODEL_ADAPTER_LAYER.md:1)。
