package com.yiyunchi.beadstudio

import com.yiyunchi.beadstudio.data.model.EmptyCellColorId
import com.yiyunchi.beadstudio.data.model.PaletteRgb
import com.yiyunchi.beadstudio.export.ProjectExportRenderer
import org.junit.Assert.assertEquals
import org.junit.Test

class ProjectExportRendererTest {
    @Test
    fun render_createsSquareImageForGrid() {
        val image = ProjectExportRenderer.render(
            cells = listOf(10, 20, 20, 10),
            gridSize = 2,
            cellSizePx = 4,
            palette = listOf(
                PaletteRgb(id = 10, name = "Warm", argb = 0xFFAA5533.toInt()),
                PaletteRgb(id = 20, name = "Cool", argb = 0xFF224488.toInt())
            )
        )

        assertEquals(8, image.width)
        assertEquals(8, image.height)
        assertEquals(64, image.pixels.size)
    }

    @Test
    fun render_fillsCellInteriorWithPaletteColor() {
        val image = ProjectExportRenderer.render(
            cells = listOf(10),
            gridSize = 1,
            cellSizePx = 4,
            palette = listOf(
                PaletteRgb(id = 10, name = "Warm", argb = 0xFFAA5533.toInt())
            )
        )

        assertEquals(0xFFAA5533.toInt(), image.pixels[1 * image.width + 1])
    }

    @Test
    fun suggestFileName_sanitizesWhitespaceAndSymbols() {
        val fileName = ProjectExportRenderer.suggestFileName(
            projectName = " 草莓 杯垫 / demo ",
            timestampMillis = 1234L
        )

        assertEquals("草莓-杯垫---demo-1234.png", fileName)
    }

    @Test
    fun totalBeadCount_ignoresEmptyCells() {
        val count = ProjectExportRenderer.totalBeadCount(
            cells = listOf(0, 1, EmptyCellColorId, EmptyCellColorId, 2)
        )

        assertEquals(3, count)
    }
}
