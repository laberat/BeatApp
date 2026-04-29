package com.yiyunchi.beadstudio

import com.yiyunchi.beadstudio.ui.editor.cellIndexAtPosition
import com.yiyunchi.beadstudio.ui.editor.cellIndexAtViewportPosition
import com.yiyunchi.beadstudio.ui.editor.clampCanvasPan
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EditorCanvasMathTest {
    @Test
    fun cellIndexAtPosition_mapsOffsetsToExpectedCells() {
        assertEquals(0, cellIndexAtPosition(5f, 5f, canvasSizePx = 80f, gridSize = 8))
        assertEquals(9, cellIndexAtPosition(15f, 15f, canvasSizePx = 80f, gridSize = 8))
        assertEquals(63, cellIndexAtPosition(79f, 79f, canvasSizePx = 80f, gridSize = 8))
    }

    @Test
    fun cellIndexAtPosition_returnsNullOutsideCanvas() {
        assertNull(cellIndexAtPosition(-1f, 10f, canvasSizePx = 80f, gridSize = 8))
        assertNull(cellIndexAtPosition(80f, 10f, canvasSizePx = 80f, gridSize = 8))
        assertNull(cellIndexAtPosition(10f, 80f, canvasSizePx = 80f, gridSize = 8))
    }

    @Test
    fun clampCanvasPan_limitsPanWithinScaledBounds() {
        assertEquals(0f, clampCanvasPan(pan = 20f, canvasSizePx = 80f, zoom = 1f))
        assertEquals(0f, clampCanvasPan(pan = 20f, canvasSizePx = 80f, zoom = 2f))
        assertEquals(-80f, clampCanvasPan(pan = -100f, canvasSizePx = 80f, zoom = 2f))
        assertEquals(-32f, clampCanvasPan(pan = -32f, canvasSizePx = 80f, zoom = 1.4f))
    }

    @Test
    fun cellIndexAtViewportPosition_mapsTouchThroughZoomAndPan() {
        assertEquals(
            18,
            cellIndexAtViewportPosition(
                x = 5f,
                y = 5f,
                canvasSizePx = 80f,
                gridSize = 8,
                zoom = 2f,
                panX = -40f,
                panY = -40f
            )
        )
    }

    @Test
    fun cellIndexAtViewportPosition_mapsMaxPanToBottomRightCells() {
        assertEquals(
            63,
            cellIndexAtViewportPosition(
                x = 79f,
                y = 79f,
                canvasSizePx = 80f,
                gridSize = 8,
                zoom = 2f,
                panX = -80f,
                panY = -80f
            )
        )
    }
}
