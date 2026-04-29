package com.yiyunchi.beadstudio

import com.yiyunchi.beadstudio.agent.guide.GuideColorUsage
import com.yiyunchi.beadstudio.agent.guide.ProjectGuideAgentInput

object TestGuideInputs {
    fun sampleProjectGuideInput(
        projectName: String = "云朵胸针",
        gridSize: Int = 16
    ): ProjectGuideAgentInput {
        return ProjectGuideAgentInput(
            projectName = projectName,
            gridSize = gridSize,
            filledCellCount = 54,
            totalCellCount = gridSize * gridSize,
            colorUsage = listOf(
                GuideColorUsage("湖水蓝", 22),
                GuideColorUsage("杏子黄", 18),
                GuideColorUsage("夜幕蓝", 14)
            )
        )
    }
}
