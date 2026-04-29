package com.yiyunchi.beadstudio

import com.yiyunchi.beadstudio.agent.guide.ProjectGuideInputFactory
import com.yiyunchi.beadstudio.data.model.EditorProject
import com.yiyunchi.beadstudio.data.model.EmptyCellColorId
import com.yiyunchi.beadstudio.data.model.ProjectStatus
import com.yiyunchi.beadstudio.data.model.ProjectSummary
import com.yiyunchi.beadstudio.data.model.defaultBeadPalette
import org.junit.Assert.assertEquals
import org.junit.Test

class ProjectGuideInputFactoryTest {
    @Test
    fun fromEditorProject_buildsGroundedGuideInput() {
        val editorProject = EditorProject(
            summary = ProjectSummary(
                id = "project-1",
                name = "测试猫咪",
                gridSize = 2,
                status = ProjectStatus.READY,
                createdAt = 1L,
                updatedAt = 2L
            ),
            cells = listOf(0, 1, 0, EmptyCellColorId)
        )

        val input = ProjectGuideInputFactory.fromEditorProject(
            editorProject = editorProject,
            palette = defaultBeadPalette
        )

        assertEquals("测试猫咪", input.projectName)
        assertEquals(2, input.gridSize)
        assertEquals(3, input.filledCellCount)
        assertEquals(4, input.totalCellCount)
        assertEquals(
            listOf("莓果红" to 2, "杏子黄" to 1),
            input.colorUsage.map { usage -> usage.colorName to usage.count }
        )
    }
}
