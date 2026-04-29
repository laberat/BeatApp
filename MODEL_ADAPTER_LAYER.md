# 模型适配层说明

## 1. 这层是干什么的

当前项目里的第一个 Agent 场景已经有两种形态：

- `RuleBasedProjectGuideAgent`
- `PromptBasedProjectGuideAgent`

它们都实现同一个 `ProjectGuideGenerator` 接口。

这样做的目的不是“多写一层”，而是把下面三件事拆开：

1. 产品入口怎么触发生成
2. 生成逻辑到底来自本地规则还是外部模型
3. 输出怎样被 Harness 校验

## 2. 当前结构

### 2.1 统一生成接口

`ProjectGuideGenerator`

它现在是 `suspend` 接口，原因是：

- 本地规则版虽然同步就能跑
- 但真实模型调用天然是异步 / 网络型操作

所以这层现在就做成未来正确的形状，避免后面再推翻 UI 和 ViewModel。

### 2.2 本地规则版

`RuleBasedProjectGuideAgent`

职责：

- 不依赖外部网络
- 直接基于输入规则生成说明
- 作为产品内默认实现

价值：

- 可演示
- 可测试
- 可作为真实模型版的回退方案

### 2.3 提示词版

`PromptBasedProjectGuideAgent`

它依赖两层：

- `ProjectGuidePromptFactory`
- `GuideTextModelGateway`

含义是：

- Prompt 怎么构造，由 prompt factory 负责
- 文本怎么向模型发送，由 gateway 负责
- 返回文本怎么解析，由 parser 负责

### 2.4 解析层

`ProjectGuideStructuredParser`

当前没有直接上 JSON SDK，而是先用了结构化文本格式：

- `TITLE:`
- `SUMMARY:`
- `MATERIALS:`
- `STEPS:`
- `WARNINGS:`

这样当前仓库就能在不引入额外网络依赖的前提下，把“提示词 -> 模型返回 -> 结构化输出”这条链路先做通。

## 3. 为什么这层对学习 Agent 很重要

你现在要真正理解的不是“怎么调一个 API”，而是：

1. Prompt 不是直接写在 ViewModel 里的
2. 模型 transport 不是直接写在产品逻辑里的
3. Parser 和 Harness 是两层不同职责

它们分别回答：

- PromptFactory：我怎么要求模型输出
- Gateway：我怎么把请求发出去
- Parser：我怎么把原始文本变成结构化结果
- Harness：我怎么判断这个结构化结果是否过线

## 4. 当前默认策略

当前 App 仍然默认使用：

- `PromptBasedProjectGuideAgent + SimulatedPromptGuideTextModelGateway`

原因很简单：

- 不需要密钥
- 不需要网络
- 能真实演练 `PromptFactory -> Gateway -> Parser -> Harness`
- 方便先把产品入口和 Harness 路径打通

同时本地规则版依然保留：

- `RuleBasedProjectGuideAgent`

它现在更像一个稳定回退实现，而不是默认实现。

当前配置入口和模式说明见 [GUIDE_GATEWAY_CONFIG.md](/Users/yiyunchi/codex/GUIDE_GATEWAY_CONFIG.md:1)。

## 5. 下一步怎么接真实模型

后面如果接 OpenAI 或其他模型，最小改动路径应该是：

1. 新建一个 `GuideTextModelGateway` 实现
2. 在里面完成真实模型调用
3. 把 `AppContainer.projectGuideGenerator` 切到 `PromptBasedProjectGuideAgent`
4. 继续复用现有 Harness 做回归

也就是说，后面真正需要替换的，主要只是 gateway 和容器装配，而不是编辑器页面本身。

## 6. 当前与 M2 的关系

虽然这层属于 Agent/Harness 学习线，但当前首页也会直接显示：

- 存储迁移状态
- Agent 当前模式
- Gateway 当前模式
- 回退策略
- 真实模型接入是否就绪

这样你在手工验证 Room 迁移时，也能同时确认产品当前到底走的是哪条 Agent 链路。
