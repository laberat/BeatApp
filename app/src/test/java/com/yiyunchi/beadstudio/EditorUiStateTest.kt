package com.yiyunchi.beadstudio

import com.yiyunchi.beadstudio.data.model.EmptyCellColorId
import com.yiyunchi.beadstudio.data.model.ProjectStatus
import com.yiyunchi.beadstudio.data.model.ProjectSummary
import com.yiyunchi.beadstudio.ui.editor.EditorUiState
import org.junit.Assert.assertEquals
import org.junit.Test

class EditorUiStateTest {
    @Test
    fun filledCellCount_countsOnlyColoredCells() {
        val uiState = EditorUiState(
            cells = listOf(
                0,
                1,
                EmptyCellColorId,
                2,
                EmptyCellColorId
            ),
            isLoading = false
        )

        assertEquals(3, uiState.filledCellCount)
    }

    @Test
    fun canClearCanvas_isTrueOnlyWhenCanvasHasColoredCells() {
        val emptyState = EditorUiState(
            cells = listOf(EmptyCellColorId, EmptyCellColorId),
            isLoading = false
        )
        val filledState = EditorUiState(
            cells = listOf(0, EmptyCellColorId),
            isLoading = false
        )

        assertEquals(false, emptyState.canClearCanvas)
        assertEquals(true, filledState.canClearCanvas)
    }

    @Test
    fun canGenerateGuide_requiresFilledCellsAndIdleState() {
        val emptyState = EditorUiState(
            cells = listOf(EmptyCellColorId, EmptyCellColorId),
            isLoading = false
        )
        val loadingState = EditorUiState(
            cells = listOf(0, EmptyCellColorId),
            project = sampleProjectSummary(),
            isLoading = true
        )
        val generatingState = EditorUiState(
            cells = listOf(0, EmptyCellColorId),
            project = sampleProjectSummary(),
            isLoading = false,
            isGeneratingGuide = true
        )
        val readyState = EditorUiState(
            cells = listOf(0, EmptyCellColorId),
            project = sampleProjectSummary(),
            isLoading = false
        )

        assertEquals(false, emptyState.canGenerateGuide)
        assertEquals(false, loadingState.canGenerateGuide)
        assertEquals(false, generatingState.canGenerateGuide)
        assertEquals(true, readyState.canGenerateGuide)
    }

    @Test
    fun projectUnavailable_usesFailureLabelsAndDisablesActions() {
        val uiState = EditorUiState(
            isLoading = false,
            project = null,
            cells = listOf(0, EmptyCellColorId),
            loadFailureHint = "作品加载失败，请返回作品列表后重试。"
        )

        assertEquals("作品暂时不可用", uiState.headerTitle)
        assertEquals("加载失败", uiState.headerStatusLabel)
        assertEquals("作品加载失败，请返回作品列表后重试。", uiState.canvasSummaryLabel)
        assertEquals("当前无法编辑、生成说明或导出 PNG，请先返回作品列表后重试。", uiState.autosaveHint)
        assertEquals(false, uiState.canGenerateGuide)
        assertEquals(false, uiState.canExportImage)
    }

    private fun sampleProjectSummary(): ProjectSummary {
        return ProjectSummary(
            id = "project-1",
            name = "测试胸针",
            gridSize = 16,
            status = ProjectStatus.DRAFT,
            createdAt = 0L,
            updatedAt = 0L
        )
    }
}
