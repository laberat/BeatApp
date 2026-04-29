# Guide Gateway 配置说明

这份文档只回答一件事：

如何在不改业务代码的前提下，切换制作说明 Agent 的网关模式。

## 1. 当前配置入口

当前通过 `app/build.gradle.kts` 里的 `BuildConfig` 字段注入：

- `GUIDE_GATEWAY_MODE`
- `GUIDE_MODEL_NAME`
- `GUIDE_API_BASE`
- `GUIDE_API_KEY_CONFIGURED`

这些字段来自 Gradle 属性：

- `guideGatewayMode`
- `guideModelName`
- `guideApiBase`
- `guideApiKeyConfigured`

## 2. 当前支持的模式

### `rule_based`

含义：

- 不走 prompt
- 不走 gateway
- 直接使用本地规则版生成

### `prompt_simulated`

含义：

- 走 `PromptFactory -> Simulated Gateway -> Parser -> Harness`
- 不需要网络
- 不需要密钥

### `prompt_placeholder`

含义：

- 走真实模型网关占位结构
- 当前不会发起外部请求
- 会自动回退到本地规则版

## 3. 典型配置示例

可以在 `~/.gradle/gradle.properties` 或项目级 Gradle 属性里设置：

```properties
guideGatewayMode=prompt_simulated
guideModelName=gpt-5.4-mini
guideApiBase=https://api.openai.com/v1
guideApiKeyConfigured=false
```

如果你只是想看真实模型接入点长什么样，但还不准备接密钥：

```properties
guideGatewayMode=prompt_placeholder
guideModelName=gpt-5.4
guideApiBase=https://api.openai.com/v1
guideApiKeyConfigured=false
```

## 4. 当前产品里会显示什么

首页工程状态卡会直接显示：

- Agent 当前模式
- Gateway 当前模式
- Harness 基线通过率
- 失败回退策略
- 当前真实模型接入是否就绪

## 5. 真接网络模型时最小改动路径

1. 新增一个真正的 `GuideTextModelGateway` 实现
2. 保持 `PromptBasedProjectGuideAgent` 不变
3. 在 `AppContainer` 按配置装配真实 gateway
4. 保留 `ResilientProjectGuideGenerator` 作为回退保护
