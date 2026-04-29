package com.yiyunchi.beadstudio.agent.guide

import com.yiyunchi.beadstudio.BuildConfig

data class GuideGatewayConfig(
    val mode: String,
    val modelName: String,
    val apiBase: String,
    val isApiKeyConfigured: Boolean
)

data class GuideGatewayResolvedConfig(
    val generatorMode: GuideGeneratorMode,
    val gatewayMode: GuideGatewayMode,
    val modelName: String,
    val apiBase: String,
    val isApiKeyConfigured: Boolean
)

enum class GuideGeneratorMode {
    RULE_BASED,
    PROMPT_SIMULATED,
    PROMPT_PLACEHOLDER
}

enum class GuideGatewayMode {
    NONE,
    SIMULATED,
    PLACEHOLDER
}

object BuildConfigGuideGatewayConfigProvider {
    fun load(): GuideGatewayConfig {
        return GuideGatewayConfig(
            mode = BuildConfig.GUIDE_GATEWAY_MODE,
            modelName = BuildConfig.GUIDE_MODEL_NAME,
            apiBase = BuildConfig.GUIDE_API_BASE,
            isApiKeyConfigured = BuildConfig.GUIDE_API_KEY_CONFIGURED
        )
    }
}

object GuideGatewayConfigResolver {
    fun resolve(config: GuideGatewayConfig): GuideGatewayResolvedConfig {
        return when (config.mode.lowercase()) {
            "rule_based" -> GuideGatewayResolvedConfig(
                generatorMode = GuideGeneratorMode.RULE_BASED,
                gatewayMode = GuideGatewayMode.NONE,
                modelName = config.modelName,
                apiBase = config.apiBase,
                isApiKeyConfigured = config.isApiKeyConfigured
            )

            "prompt_placeholder" -> GuideGatewayResolvedConfig(
                generatorMode = GuideGeneratorMode.PROMPT_PLACEHOLDER,
                gatewayMode = GuideGatewayMode.PLACEHOLDER,
                modelName = config.modelName,
                apiBase = config.apiBase,
                isApiKeyConfigured = config.isApiKeyConfigured
            )

            else -> GuideGatewayResolvedConfig(
                generatorMode = GuideGeneratorMode.PROMPT_SIMULATED,
                gatewayMode = GuideGatewayMode.SIMULATED,
                modelName = config.modelName,
                apiBase = config.apiBase,
                isApiKeyConfigured = config.isApiKeyConfigured
            )
        }
    }
}

object GuideGatewayStatusFormatter {
    fun configStatusLabel(config: GuideGatewayResolvedConfig): String {
        return when (config.gatewayMode) {
            GuideGatewayMode.NONE -> "配置：当前模式不需要模型网关"
            GuideGatewayMode.SIMULATED ->
                "配置：当前走模拟链路，目标模型 ${config.modelName}，预设 API ${config.apiBase}"

            GuideGatewayMode.PLACEHOLDER -> {
                if (config.isApiKeyConfigured) {
                    "配置：真实网关占位已就绪，模型 ${config.modelName}，可继续接 transport"
                } else {
                    "配置：真实网关占位已启用，但尚未配置密钥"
                }
            }
        }
    }
}
