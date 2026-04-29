package com.yiyunchi.beadstudio.agent.guide

class SimulatedPromptGuideTextModelGateway : GuideTextModelGateway {
    override suspend fun generateText(prompt: String): GuideTextGenerationResult {
        val lines = prompt.lines().map { line -> line.trim() }
        val projectName = lines.firstValueAfter("项目名：")
        val gridSize = lines.firstValueAfter("画布尺寸：")
        val filledCellCount = lines.firstValueAfter("已填格数：").toIntOrNull() ?: 0
        val totalCellCount = lines.firstValueAfter("总格数：").toIntOrNull() ?: 0
        val materials = lines.readMaterials()
        val dominantMaterial = materials.maxByOrNull { material -> material.count }

        val summaryTail = when {
            materials.size >= 4 -> "这张作品颜色较多，建议先分色再开做。"
            filledCellCount <= 64 -> "这是一张相对轻量的小作品，适合一次完成。"
            else -> "这张作品可以先从大色块开始，整体节奏会更稳。"
        }

        val warnings = buildList {
            if (materials.size >= 4) {
                add("颜色较多，先把相近颜色分开放，能减少串色。")
            }
            if (dominantMaterial != null && dominantMaterial.count >= filledCellCount / 2) {
                add("${dominantMaterial.colorName}占比最高，先铺这部分会更容易建立进度感。")
            }
            if (filledCellCount < totalCellCount) {
                add("当前画布还没填满，正式制作前可以再检查是否需要补背景。")
            }
        }.take(3)

        val materialsBlock = materials.joinToString(separator = "\n") { material ->
            "- ${material.colorName}|${material.count}"
        }
        val warningsBlock = warnings.joinToString(separator = "\n") { warning ->
            "- $warning"
        }.ifBlank { "- 暂无额外提醒。" }

        return GuideTextGenerationResult.Success(
            text = """
                TITLE: ${projectName}制作准备
                SUMMARY: 这份${projectName} ${gridSize} 作品已经整理好材料统计。$summaryTail
                MATERIALS:
                $materialsBlock
                STEPS:
                - 先按材料清单把每种颜色分开放好，优先准备数量最多的颜色。
                - 先铺外轮廓或最大色块，再逐步补中间细节，能减少返工。
                - 每完成一段就对照图稿检查一次，及时修正漏格和串色。
                WARNINGS:
                $warningsBlock
            """.trimIndent()
        )
    }

    private fun List<String>.firstValueAfter(prefix: String): String {
        return firstOrNull { line -> line.startsWith(prefix) }
            ?.removePrefix(prefix)
            ?.trim()
            .orEmpty()
    }

    private fun List<String>.readMaterials(): List<GuideColorUsage> {
        val headerIndex = indexOfFirst { line -> line == "材料统计：" }
        if (headerIndex == -1) return emptyList()

        val values = mutableListOf<GuideColorUsage>()
        for (index in headerIndex + 1 until size) {
            val line = this[index]
            if (!line.startsWith("- ")) {
                break
            }
            val rawValue = line.removePrefix("- ").trim()
            val separatorIndex = rawValue.lastIndexOf(":")
            if (separatorIndex == -1) continue
            val colorName = rawValue.substring(0, separatorIndex).trim()
            val count = rawValue.substring(separatorIndex + 1).trim().toIntOrNull() ?: continue
            values += GuideColorUsage(colorName = colorName, count = count)
        }
        return values
    }
}
