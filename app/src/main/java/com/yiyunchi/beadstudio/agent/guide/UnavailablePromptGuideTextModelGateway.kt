package com.yiyunchi.beadstudio.agent.guide

class UnavailablePromptGuideTextModelGateway(
    private val reason: String = "真实模型网关尚未接入"
) : GuideTextModelGateway {
    override suspend fun generateText(prompt: String): GuideTextGenerationResult {
        return GuideTextGenerationResult.Failure(
            reason = reason,
            isRetryable = false
        )
    }
}
