package com.yiyunchi.beadstudio.agent.guide

import com.yiyunchi.beadstudio.data.model.BeadColor
import com.yiyunchi.beadstudio.data.model.EditorProject
import com.yiyunchi.beadstudio.data.model.EmptyCellColorId

object ProjectGuideInputFactory {
    fun fromEditorProject(
        editorProject: EditorProject,
        palette: List<BeadColor>
    ): ProjectGuideAgentInput {
        val usage = editorProject.cells
            .filter { colorId -> colorId != EmptyCellColorId }
            .groupingBy { colorId -> colorId }
            .eachCount()
            .entries
            .sortedByDescending { entry -> entry.value }
            .mapNotNull { entry ->
                palette.firstOrNull { beadColor -> beadColor.id == entry.key }?.let { beadColor ->
                    GuideColorUsage(
                        colorName = beadColor.name,
                        count = entry.value
                    )
                }
            }

        return ProjectGuideAgentInput(
            projectName = editorProject.summary.name,
            gridSize = editorProject.summary.gridSize,
            filledCellCount = usage.sumOf { colorUsage -> colorUsage.count },
            totalCellCount = editorProject.cells.size,
            colorUsage = usage
        )
    }
}
