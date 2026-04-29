package com.yiyunchi.beadstudio

import com.yiyunchi.beadstudio.agent.guide.GuideGatewayException
import com.yiyunchi.beadstudio.agent.guide.GuideTextModelGateway
import com.yiyunchi.beadstudio.agent.guide.GuideTextGenerationResult
import com.yiyunchi.beadstudio.agent.guide.ProjectGuideHarness
import com.yiyunchi.beadstudio.agent.guide.PromptBasedProjectGuideAgent
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PromptBasedProjectGuideAgentTest {
    @Test
    fun promptBasedAgent_parsesStructuredGatewayOutput() = runBlocking {
        val input = TestGuideInputs.sampleProjectGuideInput(
            projectName = "海风挂件",
            gridSize = 16
        )
        val agent = PromptBasedProjectGuideAgent(
            gateway = object : GuideTextModelGateway {
                override suspend fun generateText(prompt: String): GuideTextGenerationResult {
                    return GuideTextGenerationResult.Success(
                        """
                            TITLE: 海风挂件制作准备
                            SUMMARY: 这份海风挂件 16x16 作品已经整理好材料统计，建议先备料再开做。
                            MATERIALS:
                            - 湖水蓝|22
                            - 杏子黄|18
                            - 夜幕蓝|14
                            STEPS:
                            - 先按材料清单把颜色分开放好。
                            - 先做大色块，再补边缘细节。
                            - 每做完一段就对照图稿检查一次。
                            WARNINGS:
                            - 当前画布还没填满，开做前先确认是否需要补背景。
                        """.trimIndent()
                    )
                }
            }
        )

        val output = agent.generate(input)
        val result = ProjectGuideHarness.evaluate(input, output)

        assertTrue(result.issues.joinToString { it.message }, result.isPassing)
    }

    @Test
    fun promptBasedAgent_throwsWhenGatewayFails() = runBlocking {
        val input = TestGuideInputs.sampleProjectGuideInput()
        val agent = PromptBasedProjectGuideAgent(
            gateway = object : GuideTextModelGateway {
                override suspend fun generateText(prompt: String): GuideTextGenerationResult {
                    return GuideTextGenerationResult.Failure(
                        reason = "mock failure",
                        isRetryable = true
                    )
                }
            }
        )

        val error = runCatching { agent.generate(input) }.exceptionOrNull()

        assertTrue(error is GuideGatewayException)
        assertEquals("guide gateway failed: mock failure", error?.message)
    }
}
