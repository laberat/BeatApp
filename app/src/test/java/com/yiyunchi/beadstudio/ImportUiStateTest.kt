package com.yiyunchi.beadstudio

import com.yiyunchi.beadstudio.ui.importer.ImportUiState
import org.junit.Assert.assertEquals
import org.junit.Test

class ImportUiStateTest {
    @Test
    fun actualUsedColorCount_andTotalBeads_areDerivedFromPrediction() {
        val uiState = ImportUiState(
            predictedUsage = mapOf(0 to 12, 3 to 8, 4 to 4)
        )

        assertEquals(3, uiState.actualUsedColorCount)
        assertEquals(24, uiState.predictedTotalBeads)
    }

    @Test
    fun cropSummaryLabel_formatsZoomAndBiasDirections() {
        val uiState = ImportUiState(
            cropZoom = 1.8f,
            cropHorizontalBias = -0.8f,
            cropVerticalBias = 0.7f
        )

        assertEquals("缩放 1.8x，取景 偏左 / 偏下", uiState.cropSummaryLabel)
    }

    @Test
    fun mappingModeDescription_changesWithDitheringFlag() {
        val smoothState = ImportUiState(useDithering = false)
        val ditherState = ImportUiState(useDithering = true)

        assertEquals("更适合保持大色块整洁，边缘更稳定。", smoothState.mappingModeDescription)
        assertEquals("更适合渐变和灰阶，但颗粒分布会更碎。", ditherState.mappingModeDescription)
    }
}
