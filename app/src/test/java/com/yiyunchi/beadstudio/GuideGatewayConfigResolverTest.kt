package com.yiyunchi.beadstudio

import com.yiyunchi.beadstudio.agent.guide.GuideGatewayConfig
import com.yiyunchi.beadstudio.agent.guide.GuideGatewayConfigResolver
import com.yiyunchi.beadstudio.agent.guide.GuideGatewayMode
import com.yiyunchi.beadstudio.agent.guide.GuideGeneratorMode
import org.junit.Assert.assertEquals
import org.junit.Test

class GuideGatewayConfigResolverTest {
    @Test
    fun ruleBasedMode_mapsToNoGateway() {
        val resolved = GuideGatewayConfigResolver.resolve(
            GuideGatewayConfig(
                mode = "rule_based",
                modelName = "gpt-5.4-mini",
                apiBase = "https://api.example.com",
                isApiKeyConfigured = false
            )
        )

        assertEquals(GuideGeneratorMode.RULE_BASED, resolved.generatorMode)
        assertEquals(GuideGatewayMode.NONE, resolved.gatewayMode)
    }

    @Test
    fun promptPlaceholderMode_mapsToPlaceholderGateway() {
        val resolved = GuideGatewayConfigResolver.resolve(
            GuideGatewayConfig(
                mode = "prompt_placeholder",
                modelName = "gpt-5.4",
                apiBase = "https://api.openai.com/v1",
                isApiKeyConfigured = true
            )
        )

        assertEquals(GuideGeneratorMode.PROMPT_PLACEHOLDER, resolved.generatorMode)
        assertEquals(GuideGatewayMode.PLACEHOLDER, resolved.gatewayMode)
    }

    @Test
    fun unknownMode_fallsBackToPromptSimulated() {
        val resolved = GuideGatewayConfigResolver.resolve(
            GuideGatewayConfig(
                mode = "anything_else",
                modelName = "gpt-5.4-mini",
                apiBase = "https://api.openai.com/v1",
                isApiKeyConfigured = false
            )
        )

        assertEquals(GuideGeneratorMode.PROMPT_SIMULATED, resolved.generatorMode)
        assertEquals(GuideGatewayMode.SIMULATED, resolved.gatewayMode)
    }
}
