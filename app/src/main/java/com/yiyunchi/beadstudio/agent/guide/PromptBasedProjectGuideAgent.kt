package com.yiyunchi.beadstudio.agent.guide

sealed interface GuideTextGenerationResult {
    data class Success(val text: String) : GuideTextGenerationResult
    data class Failure(
        val reason: String,
        val isRetryable: Boolean
    ) : GuideTextGenerationResult
}

class GuideGatewayException(
    message: String
) : IllegalStateException(message)

interface GuideTextModelGateway {
    suspend fun generateText(prompt: String): GuideTextGenerationResult
}

class PromptBasedProjectGuideAgent(
    private val gateway: GuideTextModelGateway
) : ProjectGuideGenerator {
    override suspend fun generate(input: ProjectGuideAgentInput): ProjectGuideAgentOutput {
        val prompt = ProjectGuidePromptFactory.build(input)
        val responseText = when (val result = gateway.generateText(prompt)) {
            is GuideTextGenerationResult.Success -> result.text
            is GuideTextGenerationResult.Failure -> {
                throw GuideGatewayException("guide gateway failed: ${result.reason}")
            }
        }
        return ProjectGuideStructuredParser.parse(responseText)
    }
}
