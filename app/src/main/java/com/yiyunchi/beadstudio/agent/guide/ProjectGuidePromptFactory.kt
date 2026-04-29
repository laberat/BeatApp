package com.yiyunchi.beadstudio.agent.guide

object ProjectGuidePromptFactory {
    fun build(input: ProjectGuideAgentInput): String {
        val materialsBlock = input.colorUsage.joinToString(separator = "\n") { usage ->
            "- ${usage.colorName}: ${usage.count}"
        }

        return """
            你是一个拼豆制作准备助手。请基于确定性统计信息，生成制作准备说明。
            你不能改写材料数量，材料清单必须与输入完全一致。
            输出必须严格使用下面的结构化文本格式：
            TITLE: <一句标题>
            SUMMARY: <一句摘要>
            MATERIALS:
            - 颜色名|数量
            STEPS:
            - 步骤 1
            - 步骤 2
            - 步骤 3
            WARNINGS:
            - 提醒 1

            输入信息：
            项目名：${input.projectName}
            画布尺寸：${input.gridSize}x${input.gridSize}
            已填格数：${input.filledCellCount}
            总格数：${input.totalCellCount}
            材料统计：
            $materialsBlock
        """.trimIndent()
    }
}
