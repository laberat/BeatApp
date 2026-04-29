package com.yiyunchi.beadstudio

import com.yiyunchi.beadstudio.agent.guide.GuideColorUsage
import com.yiyunchi.beadstudio.agent.guide.ProjectGuideAgentInput
import com.yiyunchi.beadstudio.agent.guide.ProjectGuideAgentOutput
import com.yiyunchi.beadstudio.agent.guide.ProjectGuideHarness
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ProjectGuideHarnessTest {
    @Test
    fun validGuideOutput_passesHarness() {
        val input = sampleInput()
        val output = ProjectGuideAgentOutput(
            title = "猫咪杯垫制作准备",
            summary = "这份猫咪杯垫 16x16 作品已经可以开做，先按材料清单备料。",
            materials = input.colorUsage,
            steps = listOf(
                "先按材料清单把每种颜色分开放好，避免制作时来回翻找。",
                "从大色块开始铺，先完成轮廓和背景，再补中间细节。",
                "每完成一段就对照一次图稿，确认没有漏格或串色。"
            ),
            warnings = listOf("先做外轮廓，能减少后续返工。")
        )

        val result = ProjectGuideHarness.evaluate(input, output)

        assertTrue(result.isPassing)
        assertTrue(result.issues.isEmpty())
    }

    @Test
    fun mismatchedMaterials_failsHarness() {
        val input = sampleInput()
        val output = ProjectGuideAgentOutput(
            title = "猫咪杯垫制作准备",
            summary = "猫咪杯垫这张作品先备料再开做。",
            materials = listOf(GuideColorUsage("莓果红", 99)),
            steps = listOf(
                "先备料。",
                "再铺大色块。",
                "最后检查。"
            ),
            warnings = emptyList()
        )

        val result = ProjectGuideHarness.evaluate(input, output)

        assertFalse(result.isPassing)
        assertEquals("materials", result.issues.first().field)
    }

    @Test
    fun tooFewSteps_failsHarness() {
        val input = sampleInput()
        val output = ProjectGuideAgentOutput(
            title = "猫咪杯垫制作准备",
            summary = "这份猫咪杯垫 16x16 作品已经可以开做。",
            materials = input.colorUsage,
            steps = listOf("先备料。", "再检查。"),
            warnings = emptyList()
        )

        val result = ProjectGuideHarness.evaluate(input, output)

        assertFalse(result.isPassing)
        assertEquals("steps", result.issues.first().field)
    }

    private fun sampleInput(): ProjectGuideAgentInput {
        return ProjectGuideAgentInput(
            projectName = "猫咪杯垫",
            gridSize = 16,
            filledCellCount = 42,
            totalCellCount = 256,
            colorUsage = listOf(
                GuideColorUsage("莓果红", 18),
                GuideColorUsage("杏子黄", 14),
                GuideColorUsage("湖水蓝", 10)
            )
        )
    }
}
