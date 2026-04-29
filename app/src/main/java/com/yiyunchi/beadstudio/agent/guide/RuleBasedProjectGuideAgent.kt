package com.yiyunchi.beadstudio.agent.guide

interface ProjectGuideGenerator {
    suspend fun generate(input: ProjectGuideAgentInput): ProjectGuideAgentOutput
}

class RuleBasedProjectGuideAgent : ProjectGuideGenerator {
    override suspend fun generate(input: ProjectGuideAgentInput): ProjectGuideAgentOutput {
        val topColor = input.colorUsage.firstOrNull()
        val complexityHint = when {
            input.filledCellCount <= 64 -> "这是一张相对轻量的小作品，适合一次完成。"
            input.colorUsage.size >= 4 -> "这张作品颜色较多，建议先分色再开做。"
            else -> "这张作品可以先从大色块开始，整体节奏会更稳。"
        }

        val warnings = buildList {
            if (input.colorUsage.size >= 4) {
                add("颜色较多，先把相近颜色分开放，能减少串色。")
            }
            if (topColor != null && topColor.count >= input.filledCellCount / 2) {
                add("${topColor.colorName}占比最高，先铺这部分会更容易建立进度感。")
            }
            if (input.filledCellCount < input.totalCellCount) {
                add("当前画布还没填满，正式制作前可以再检查是否需要补背景。")
            }
        }.take(3)

        return ProjectGuideAgentOutput(
            title = "${input.projectName}制作准备",
            summary = "这份 ${input.projectName} ${input.gridSize}x${input.gridSize} 作品已经整理好材料统计。$complexityHint",
            materials = input.colorUsage,
            steps = listOf(
                "先按材料清单把每种颜色分开放好，优先准备数量最多的颜色。",
                "先铺外轮廓或最大色块，再逐步补中间细节，能减少返工。",
                "每完成一段就对照图稿检查一次，及时修正漏格和串色。"
            ),
            warnings = warnings
        )
    }
}
