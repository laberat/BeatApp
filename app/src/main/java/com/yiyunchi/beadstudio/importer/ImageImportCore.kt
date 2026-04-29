package com.yiyunchi.beadstudio.importer

import com.yiyunchi.beadstudio.data.model.PaletteRgb
import kotlin.math.roundToInt

data class RawImage(
    val width: Int,
    val height: Int,
    val pixels: IntArray
)

data class PixelGrid(
    val width: Int,
    val height: Int,
    val pixels: IntArray
)

data class CropSpec(
    val zoom: Float = 1f,
    val horizontalBias: Float = 0f,
    val verticalBias: Float = 0f
)

data class AdaptiveTemplate(
    val selectedPalette: List<PaletteRgb>,
    val colorIds: List<Int>,
    val usage: Map<Int, Int>
)

object ImageImportCore {
    fun generateTemplate(
        image: RawImage,
        targetWidth: Int,
        targetHeight: Int,
        palette: List<PaletteRgb>,
        cropSpec: CropSpec = CropSpec(),
        useDithering: Boolean = false
    ): List<Int> {
        val cropped = cropToSquare(
            image = image,
            cropSpec = cropSpec
        )
        val sampled = sampleToGrid(
            image = cropped,
            targetWidth = targetWidth,
            targetHeight = targetHeight
        )
        return mapGridToPalette(
            grid = sampled,
            palette = palette,
            useDithering = useDithering
        )
    }

    fun generateAdaptiveTemplate(
        image: RawImage,
        targetWidth: Int,
        targetHeight: Int,
        palette: List<PaletteRgb>,
        maxColorCount: Int,
        cropSpec: CropSpec = CropSpec(),
        useDithering: Boolean = false
    ): AdaptiveTemplate {
        require(maxColorCount > 0) { "Maximum color count must be positive." }

        val cropped = cropToSquare(
            image = image,
            cropSpec = cropSpec
        )
        val sampled = sampleToGrid(
            image = cropped,
            targetWidth = targetWidth,
            targetHeight = targetHeight
        )
        val selectedPalette = selectBestPaletteSubset(
            grid = sampled,
            palette = palette,
            maxColorCount = maxColorCount
        )
        val colorIds = mapGridToPalette(
            grid = sampled,
            palette = selectedPalette,
            useDithering = useDithering
        )
        return AdaptiveTemplate(
            selectedPalette = selectedPalette,
            colorIds = colorIds,
            usage = countPaletteUsage(colorIds)
        )
    }

    fun cropToSquare(
        image: RawImage,
        cropSpec: CropSpec = CropSpec()
    ): RawImage {
        require(image.width > 0 && image.height > 0) { "Source image must be non-empty." }
        require(image.pixels.size == image.width * image.height) {
            "Pixel array size must match source dimensions."
        }

        val clampedZoom = cropSpec.zoom.coerceIn(1f, 3f)
        val baseCropSize = minOf(image.width, image.height)
        val cropSize = (baseCropSize / clampedZoom).roundToInt().coerceAtLeast(1)

        val maxOffsetX = (image.width - cropSize).coerceAtLeast(0)
        val maxOffsetY = (image.height - cropSize).coerceAtLeast(0)
        val horizontalBias = cropSpec.horizontalBias.coerceIn(-1f, 1f)
        val verticalBias = cropSpec.verticalBias.coerceIn(-1f, 1f)

        val left = (((horizontalBias + 1f) / 2f) * maxOffsetX).roundToInt()
            .coerceIn(0, maxOffsetX)
        val top = (((verticalBias + 1f) / 2f) * maxOffsetY).roundToInt()
            .coerceIn(0, maxOffsetY)

        val output = IntArray(cropSize * cropSize)
        for (row in 0 until cropSize) {
            for (column in 0 until cropSize) {
                val sourceX = left + column
                val sourceY = top + row
                output[row * cropSize + column] =
                    image.pixels[sourceY * image.width + sourceX]
            }
        }

        return RawImage(
            width = cropSize,
            height = cropSize,
            pixels = output
        )
    }

    fun sampleToGrid(
        image: RawImage,
        targetWidth: Int,
        targetHeight: Int
    ): PixelGrid {
        require(image.width > 0 && image.height > 0) { "Source image must be non-empty." }
        require(targetWidth > 0 && targetHeight > 0) { "Target size must be non-empty." }
        require(image.pixels.size == image.width * image.height) {
            "Pixel array size must match source dimensions."
        }

        val output = IntArray(targetWidth * targetHeight)
        for (targetY in 0 until targetHeight) {
            val sourceY = centeredSampleIndex(
                targetIndex = targetY,
                sourceSize = image.height,
                targetSize = targetHeight
            )
            for (targetX in 0 until targetWidth) {
                val sourceX = centeredSampleIndex(
                    targetIndex = targetX,
                    sourceSize = image.width,
                    targetSize = targetWidth
                )
                output[targetY * targetWidth + targetX] =
                    image.pixels[sourceY * image.width + sourceX]
            }
        }

        return PixelGrid(
            width = targetWidth,
            height = targetHeight,
            pixels = output
        )
    }

    fun mapGridToPalette(
        grid: PixelGrid,
        palette: List<PaletteRgb>,
        useDithering: Boolean = false
    ): List<Int> {
        require(palette.isNotEmpty()) { "Palette must not be empty." }

        if (useDithering) {
            return mapGridToPaletteWithDithering(
                grid = grid,
                palette = palette
            )
        }

        return grid.pixels.map { pixel ->
            nearestPaletteColorId(pixel, palette)
        }
    }

    fun nearestPaletteColorId(
        argb: Int,
        palette: List<PaletteRgb>
    ): Int {
        require(palette.isNotEmpty()) { "Palette must not be empty." }

        val targetRed = red(argb)
        val targetGreen = green(argb)
        val targetBlue = blue(argb)

        return nearestPaletteColor(
            red = targetRed,
            green = targetGreen,
            blue = targetBlue,
            palette = palette
        ).id
    }

    fun countPaletteUsage(colorIds: List<Int>): Map<Int, Int> {
        return colorIds.groupingBy { it }.eachCount()
    }

    fun selectBestPaletteSubset(
        grid: PixelGrid,
        palette: List<PaletteRgb>,
        maxColorCount: Int
    ): List<PaletteRgb> {
        require(palette.isNotEmpty()) { "Palette must not be empty." }
        require(maxColorCount > 0) { "Maximum color count must be positive." }

        val subsetSize = maxColorCount.coerceAtMost(palette.size)
        if (subsetSize == palette.size) {
            return palette
        }

        var bestSubset: List<PaletteRgb>? = null
        var bestScore = Long.MAX_VALUE
        for (candidate in palette.combinations(subsetSize)) {
            val candidateScore = paletteScore(
                pixels = grid.pixels,
                palette = candidate
            )
            if (bestSubset == null || candidateScore < bestScore) {
                bestSubset = candidate
                bestScore = candidateScore
                continue
            }

            if (candidateScore == bestScore && comparePaletteIds(candidate, bestSubset) < 0) {
                bestSubset = candidate
                bestScore = candidateScore
            }
        }

        return checkNotNull(bestSubset)
    }

    private fun mapGridToPaletteWithDithering(
        grid: PixelGrid,
        palette: List<PaletteRgb>
    ): List<Int> {
        val redBuffer = DoubleArray(grid.pixels.size) { index ->
            red(grid.pixels[index]).toDouble()
        }
        val greenBuffer = DoubleArray(grid.pixels.size) { index ->
            green(grid.pixels[index]).toDouble()
        }
        val blueBuffer = DoubleArray(grid.pixels.size) { index ->
            blue(grid.pixels[index]).toDouble()
        }
        val output = MutableList(grid.pixels.size) { 0 }

        for (row in 0 until grid.height) {
            for (column in 0 until grid.width) {
                val index = row * grid.width + column
                val currentRed = clampChannel(redBuffer[index])
                val currentGreen = clampChannel(greenBuffer[index])
                val currentBlue = clampChannel(blueBuffer[index])
                val matchedColor = nearestPaletteColor(
                    red = currentRed,
                    green = currentGreen,
                    blue = currentBlue,
                    palette = palette
                )

                output[index] = matchedColor.id

                val matchedRed = red(matchedColor.argb)
                val matchedGreen = green(matchedColor.argb)
                val matchedBlue = blue(matchedColor.argb)
                val errorRed = redBuffer[index] - matchedRed
                val errorGreen = greenBuffer[index] - matchedGreen
                val errorBlue = blueBuffer[index] - matchedBlue

                diffuseError(
                    width = grid.width,
                    height = grid.height,
                    column = column + 1,
                    row = row,
                    redBuffer = redBuffer,
                    greenBuffer = greenBuffer,
                    blueBuffer = blueBuffer,
                    errorRed = errorRed,
                    errorGreen = errorGreen,
                    errorBlue = errorBlue,
                    weight = 7.0 / 16.0
                )
                diffuseError(
                    width = grid.width,
                    height = grid.height,
                    column = column - 1,
                    row = row + 1,
                    redBuffer = redBuffer,
                    greenBuffer = greenBuffer,
                    blueBuffer = blueBuffer,
                    errorRed = errorRed,
                    errorGreen = errorGreen,
                    errorBlue = errorBlue,
                    weight = 3.0 / 16.0
                )
                diffuseError(
                    width = grid.width,
                    height = grid.height,
                    column = column,
                    row = row + 1,
                    redBuffer = redBuffer,
                    greenBuffer = greenBuffer,
                    blueBuffer = blueBuffer,
                    errorRed = errorRed,
                    errorGreen = errorGreen,
                    errorBlue = errorBlue,
                    weight = 5.0 / 16.0
                )
                diffuseError(
                    width = grid.width,
                    height = grid.height,
                    column = column + 1,
                    row = row + 1,
                    redBuffer = redBuffer,
                    greenBuffer = greenBuffer,
                    blueBuffer = blueBuffer,
                    errorRed = errorRed,
                    errorGreen = errorGreen,
                    errorBlue = errorBlue,
                    weight = 1.0 / 16.0
                )
            }
        }

        return output
    }

    private fun nearestPaletteColor(
        red: Int,
        green: Int,
        blue: Int,
        palette: List<PaletteRgb>
    ): PaletteRgb {
        return palette.minBy { candidate ->
            perceptualColorDistanceScore(
                redA = red,
                greenA = green,
                blueA = blue,
                redB = red(candidate.argb),
                greenB = green(candidate.argb),
                blueB = blue(candidate.argb)
            )
        }
    }

    private fun centeredSampleIndex(
        targetIndex: Int,
        sourceSize: Int,
        targetSize: Int
    ): Int {
        val sample = (((targetIndex + 0.5f) * sourceSize) / targetSize).toInt()
        return sample.coerceIn(0, sourceSize - 1)
    }

    private fun perceptualColorDistanceScore(
        redA: Int,
        greenA: Int,
        blueA: Int,
        redB: Int,
        greenB: Int,
        blueB: Int
    ): Long {
        val deltaRed = redA - redB
        val deltaGreen = greenA - greenB
        val deltaBlue = blueA - blueB
        val meanRed = (redA + redB) / 2L

        val weightedRed = ((512L + meanRed) * deltaRed * deltaRed) shr 8
        val weightedGreen = 4L * deltaGreen * deltaGreen
        val weightedBlue = ((767L - meanRed) * deltaBlue * deltaBlue) shr 8
        return weightedRed + weightedGreen + weightedBlue
    }

    private fun paletteScore(
        pixels: IntArray,
        palette: List<PaletteRgb>
    ): Long {
        return pixels.sumOf { pixel ->
            palette.minOf { candidate ->
                perceptualColorDistanceScore(
                    redA = red(pixel),
                    greenA = green(pixel),
                    blueA = blue(pixel),
                    redB = red(candidate.argb),
                    greenB = green(candidate.argb),
                    blueB = blue(candidate.argb)
                ).toLong()
            }
        }
    }

    private fun comparePaletteIds(
        first: List<PaletteRgb>,
        second: List<PaletteRgb>
    ): Int {
        for (index in first.indices) {
            val difference = first[index].id - second[index].id
            if (difference != 0) {
                return difference
            }
        }
        return 0
    }

    private fun diffuseError(
        width: Int,
        height: Int,
        column: Int,
        row: Int,
        redBuffer: DoubleArray,
        greenBuffer: DoubleArray,
        blueBuffer: DoubleArray,
        errorRed: Double,
        errorGreen: Double,
        errorBlue: Double,
        weight: Double
    ) {
        if (column !in 0 until width || row !in 0 until height) {
            return
        }

        val index = row * width + column
        redBuffer[index] += errorRed * weight
        greenBuffer[index] += errorGreen * weight
        blueBuffer[index] += errorBlue * weight
    }

    private fun clampChannel(value: Double): Int {
        return value.roundToInt().coerceIn(0, 255)
    }

    private fun red(argb: Int): Int = (argb shr 16) and 0xFF
    private fun green(argb: Int): Int = (argb shr 8) and 0xFF
    private fun blue(argb: Int): Int = argb and 0xFF
}

private fun <T> List<T>.combinations(size: Int): List<List<T>> {
    if (size == 0) return listOf(emptyList())
    if (size > this.size) return emptyList()

    val results = mutableListOf<List<T>>()

    fun collect(startIndex: Int, current: MutableList<T>) {
        if (current.size == size) {
            results += current.toList()
            return
        }

        val remaining = size - current.size
        val lastStart = this.size - remaining
        for (index in startIndex..lastStart) {
            current += this[index]
            collect(index + 1, current)
            current.removeAt(current.lastIndex)
        }
    }

    collect(startIndex = 0, current = mutableListOf())
    return results
}
