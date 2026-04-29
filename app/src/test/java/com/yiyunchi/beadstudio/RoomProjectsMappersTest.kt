package com.yiyunchi.beadstudio

import com.yiyunchi.beadstudio.data.local.ProjectCanvasEntity
import com.yiyunchi.beadstudio.data.local.ProjectEntity
import com.yiyunchi.beadstudio.data.local.ProjectWithCanvas
import com.yiyunchi.beadstudio.data.local.toCells
import com.yiyunchi.beadstudio.data.local.toCellsJson
import com.yiyunchi.beadstudio.data.local.toEditorProject
import com.yiyunchi.beadstudio.data.local.toEntity
import com.yiyunchi.beadstudio.data.local.toProjectSummary
import com.yiyunchi.beadstudio.data.model.EmptyCellColorId
import com.yiyunchi.beadstudio.data.model.ProjectStatus
import com.yiyunchi.beadstudio.data.model.ProjectSummary
import org.junit.Assert.assertEquals
import org.junit.Test

class RoomProjectsMappersTest {
    @Test
    fun projectSummaryRoundTrip_preservesCoreFields() {
        val summary = ProjectSummary(
            id = "project-1",
            name = "房间迁移测试",
            gridSize = 32,
            status = ProjectStatus.READY,
            createdAt = 100L,
            updatedAt = 200L
        )

        val restored = summary.toEntity().toProjectSummary()

        assertEquals(summary, restored)
    }

    @Test
    fun cellsJson_restoresMissingCellsAsEmpty() {
        val restored = "[1,2,3]".toCells(gridSize = 2)

        assertEquals(listOf(1, 2, 3, EmptyCellColorId), restored)
    }

    @Test
    fun projectWithCanvas_mapsToEditorProject() {
        val project = ProjectEntity(
            id = "project-2",
            name = "画布映射",
            gridSize = 2,
            status = ProjectStatus.DRAFT.name,
            createdAt = 10L,
            updatedAt = 20L
        )
        val canvas = ProjectCanvasEntity(
            projectId = project.id,
            cellsJson = listOf(4, EmptyCellColorId, 2, 1).toCellsJson()
        )

        val editorProject = ProjectWithCanvas(
            project = project,
            canvas = canvas
        ).toEditorProject()

        assertEquals(project.id, editorProject.summary.id)
        assertEquals(listOf(4, EmptyCellColorId, 2, 1), editorProject.cells)
    }
}
