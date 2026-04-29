package com.yiyunchi.beadstudio.data.local

import com.yiyunchi.beadstudio.data.model.EditorProject
import com.yiyunchi.beadstudio.data.model.EmptyCellColorId
import com.yiyunchi.beadstudio.data.model.ProjectStatus
import com.yiyunchi.beadstudio.data.model.ProjectSummary

internal fun ProjectEntity.toProjectSummary(): ProjectSummary {
    return ProjectSummary(
        id = id,
        name = name,
        gridSize = gridSize,
        status = ProjectStatus.valueOf(status),
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

internal fun ProjectSummary.toEntity(): ProjectEntity {
    return ProjectEntity(
        id = id,
        name = name,
        gridSize = gridSize,
        status = status.name,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}

internal fun ProjectWithCanvas.toEditorProject(): EditorProject {
    return EditorProject(
        summary = project.toProjectSummary(),
        cells = canvas?.cellsJson.orEmpty().toCells(project.gridSize)
    )
}

internal fun List<Int>.toCellsJson(): String {
    return joinToString(
        separator = ",",
        prefix = "[",
        postfix = "]"
    )
}

internal fun String.toCells(gridSize: Int): List<Int> {
    val expectedSize = gridSize * gridSize
    if (isBlank()) {
        return List(expectedSize) { EmptyCellColorId }
    }

    return runCatching {
        val normalizedValues = removePrefix("[")
            .removeSuffix("]")
            .split(",")
            .map { token -> token.trim() }
            .filter { token -> token.isNotEmpty() }
        List(expectedSize) { index ->
            if (index < normalizedValues.size) {
                normalizedValues[index].toIntOrNull() ?: EmptyCellColorId
            } else {
                EmptyCellColorId
            }
        }
    }.getOrElse {
        List(expectedSize) { EmptyCellColorId }
    }
}
