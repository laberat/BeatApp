package com.yiyunchi.beadstudio

import com.yiyunchi.beadstudio.agent.guide.GuideGatewayMode
import com.yiyunchi.beadstudio.agent.guide.GuideGatewayResolvedConfig
import com.yiyunchi.beadstudio.agent.guide.GuideGatewayStatusFormatter
import com.yiyunchi.beadstudio.agent.guide.GuideGeneratorMode
import org.junit.Assert.assertEquals
import org.junit.Test

class GuideGatewayStatusFormatterTest {
    @Test
    fun simulatedMode_reportsConfiguredModelAndApi() {
        val label = GuideGatewayStatusFormatter.configStatusLabel(
            GuideGatewayResolvedConfig(
                generatorMode = GuideGeneratorMode.PROMPT_SIMULATED,
                gatewayMode = GuideGatewayMode.SIMULATED,
                modelName = "gpt-5.4-mini",
                apiBase = "https://api.openai.com/v1",
                isApiKeyConfigured = false
            )
        )

        assertEquals(
            "配置：当前走模拟链路，目标模型 gpt-5.4-mini，预设 API https://api.openai.com/v1",
            label
        )
    }

    @Test
    fun placeholderWithoutKey_reportsNotReady() {
        val label = GuideGatewayStatusFormatter.configStatusLabel(
            GuideGatewayResolvedConfig(
                generatorMode = GuideGeneratorMode.PROMPT_PLACEHOLDER,
                gatewayMode = GuideGatewayMode.PLACEHOLDER,
                modelName = "gpt-5.4",
                apiBase = "https://api.openai.com/v1",
                isApiKeyConfigured = false
            )
        )

        assertEquals("配置：真实网关占位已启用，但尚未配置密钥", label)
    }
}
