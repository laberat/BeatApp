package com.yiyunchi.beadstudio

import com.yiyunchi.beadstudio.agent.guide.GuideColorUsage
import com.yiyunchi.beadstudio.agent.guide.ProjectGuideAgentInput
import com.yiyunchi.beadstudio.agent.guide.ProjectGuidePromptFactory
import org.junit.Assert.assertTrue
import org.junit.Test

class ProjectGuidePromptFactoryTest {
    @Test
    fun build_containsGroundTruthFieldsAndFormatInstructions() {
        val prompt = ProjectGuidePromptFactory.build(
            ProjectGuideAgentInput(
                projectName = "月亮胸针",
                gridSize = 16,
                filledCellCount = 28,
                totalCellCount = 256,
                colorUsage = listOf(
                    GuideColorUsage("杏子黄", 18),
                    GuideColorUsage("夜幕蓝", 10)
                )
            )
        )

        assertTrue(prompt.contains("项目名：月亮胸针"))
        assertTrue(prompt.contains("画布尺寸：16x16"))
        assertTrue(prompt.contains("- 杏子黄: 18"))
        assertTrue(prompt.contains("TITLE: <一句标题>"))
        assertTrue(prompt.contains("MATERIALS:"))
    }
}
