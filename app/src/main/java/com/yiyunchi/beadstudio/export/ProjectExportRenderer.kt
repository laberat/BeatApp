package com.yiyunchi.beadstudio.export

import com.yiyunchi.beadstudio.data.model.EmptyCellColorId
import com.yiyunchi.beadstudio.data.model.PaletteRgb
import com.yiyunchi.beadstudio.data.model.defaultPaletteRgb

data class RenderedGridImage(
    val width: Int,
    val height: Int,
    val pixels: IntArray
)

object ProjectExportRenderer {
    private const val DefaultCellSizePx = 32
    private const val DefaultGridLineColor = 0xFFE5E7E2.toInt()
    private const val DefaultEmptyCellColor = 0xFFF9F7F1.toInt()

    fun render(
        cells: List<Int>,
        gridSize: Int,
        cellSizePx: Int = DefaultCellSizePx,
        palette: List<PaletteRgb> = defaultPaletteRgb
    ): RenderedGridImage {
        require(gridSize > 0) { "Grid size must be positive." }
        require(cellSizePx > 0) { "Cell size must be positive." }
        require(cells.size == gridSize * gridSize) { "Cell count must match grid size." }

        val imageSize = gridSize * cellSizePx
        val pixels = IntArray(imageSize * imageSize)

        for (row in 0 until gridSize) {
            for (column in 0 until gridSize) {
                val colorId = cells[row * gridSize + column]
                val fillColor = palette.firstOrNull { it.id == colorId }?.argb ?: DefaultEmptyCellColor
                val startX = column * cellSizePx
                val startY = row * cellSizePx
                val endX = startX + cellSizePx
                val endY = startY + cellSizePx

                for (y in startY until endY) {
                    for (x in startX until endX) {
                        val isGridLine = x == startX || y == startY
                        pixels[y * imageSize + x] = if (isGridLine) {
                            DefaultGridLineColor
                        } else {
                            fillColor
                        }
                    }
                }
            }
        }

        return RenderedGridImage(
            width = imageSize,
            height = imageSize,
            pixels = pixels
        )
    }

    fun suggestFileName(projectName: String, timestampMillis: Long): String {
        val sanitizedName = projectName
            .trim()
            .ifBlank { "bead-project" }
            .replace(unsafeFileNameCharacters, "-")
            .replace(whitespaceRegex, "-")
            .trim('-')
            .ifBlank { "bead-project" }

        return "${sanitizedName.lowercase()}-$timestampMillis.png"
    }

    fun totalBeadCount(cells: List<Int>): Int {
        return cells.count { it != EmptyCellColorId }
    }

    private val unsafeFileNameCharacters = Regex("[^A-Za-z0-9\\u4E00-\\u9FFF_-]")
    private val whitespaceRegex = Regex("\\s+")
}
