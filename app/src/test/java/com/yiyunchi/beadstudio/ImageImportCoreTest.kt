package com.yiyunchi.beadstudio

import com.yiyunchi.beadstudio.data.model.PaletteRgb
import com.yiyunchi.beadstudio.importer.PixelGrid
import com.yiyunchi.beadstudio.importer.CropSpec
import com.yiyunchi.beadstudio.importer.ImageImportCore
import com.yiyunchi.beadstudio.importer.RawImage
import org.junit.Assert.assertEquals
import org.junit.Test

class ImageImportCoreTest {
    @Test
    fun sampleToGrid_usesCenteredNearestSampling() {
        val rawImage = RawImage(
            width = 4,
            height = 4,
            pixels = intArrayOf(
                0, 1, 2, 3,
                4, 5, 6, 7,
                8, 9, 10, 11,
                12, 13, 14, 15
            )
        )

        val grid = ImageImportCore.sampleToGrid(
            image = rawImage,
            targetWidth = 2,
            targetHeight = 2
        )

        assertEquals(listOf(5, 7, 13, 15), grid.pixels.toList())
    }

    @Test
    fun nearestPaletteColorId_returnsClosestRgbMatch() {
        val palette = listOf(
            PaletteRgb(id = 10, name = "Dark", argb = 0xFF222222.toInt()),
            PaletteRgb(id = 20, name = "Red", argb = 0xFFDD5555.toInt()),
            PaletteRgb(id = 30, name = "Blue", argb = 0xFF4477CC.toInt())
        )

        val matched = ImageImportCore.nearestPaletteColorId(
            argb = 0xFFD95B6A.toInt(),
            palette = palette
        )

        assertEquals(20, matched)
    }

    @Test
    fun nearestPaletteColorId_prefersPerceptuallyCloserColor() {
        val palette = listOf(
            PaletteRgb(id = 10, name = "Berry Red", argb = 0xFFFF0000.toInt()),
            PaletteRgb(id = 20, name = "Leaf Green", argb = 0xFF6FB07F.toInt())
        )

        val matched = ImageImportCore.nearestPaletteColorId(
            argb = 0xFF000000.toInt(),
            palette = palette
        )

        assertEquals(10, matched)
    }

    @Test
    fun countPaletteUsage_countsEachColorId() {
        val usage = ImageImportCore.countPaletteUsage(listOf(1, 2, 1, 3, 2, 1))

        assertEquals(mapOf(1 to 3, 2 to 2, 3 to 1), usage)
    }

    @Test
    fun generateTemplate_respectsProvidedPaletteSubset() {
        val rawImage = RawImage(
            width = 2,
            height = 2,
            pixels = intArrayOf(
                0xFFD95B6A.toInt(), 0xFF2D4059.toInt(),
                0xFFD95B6A.toInt(), 0xFF2D4059.toInt()
            )
        )
        val limitedPalette = listOf(
            PaletteRgb(id = 10, name = "Warm", argb = 0xFFD95B6A.toInt()),
            PaletteRgb(id = 20, name = "Dark", argb = 0xFF2D4059.toInt())
        )

        val result = ImageImportCore.generateTemplate(
            image = rawImage,
            targetWidth = 2,
            targetHeight = 2,
            palette = limitedPalette
        )

        assertEquals(listOf(10, 20, 10, 20), result)
    }

    @Test
    fun mapGridToPalette_withDithering_diffusesQuantizationError() {
        val grid = PixelGrid(
            width = 2,
            height = 2,
            pixels = intArrayOf(
                0xFF808080.toInt(), 0xFF808080.toInt(),
                0xFF808080.toInt(), 0xFF808080.toInt()
            )
        )
        val palette = listOf(
            PaletteRgb(id = 0, name = "Black", argb = 0xFF000000.toInt()),
            PaletteRgb(id = 1, name = "White", argb = 0xFFFFFFFF.toInt())
        )

        val withoutDithering = ImageImportCore.mapGridToPalette(
            grid = grid,
            palette = palette,
            useDithering = false
        )
        val withDithering = ImageImportCore.mapGridToPalette(
            grid = grid,
            palette = palette,
            useDithering = true
        )

        assertEquals(listOf(1, 1, 1, 1), withoutDithering)
        assertEquals(listOf(1, 0, 0, 1), withDithering)
    }

    @Test
    fun selectBestPaletteSubset_prefersClosestColorsForCurrentGrid() {
        val grid = PixelGrid(
            width = 2,
            height = 2,
            pixels = intArrayOf(
                0xFFD95B6A.toInt(), 0xFF5FA8D3.toInt(),
                0xFFD95B6A.toInt(), 0xFF5FA8D3.toInt()
            )
        )
        val palette = listOf(
            PaletteRgb(id = 1, name = "Warm Yellow", argb = 0xFFF2C14E.toInt()),
            PaletteRgb(id = 2, name = "Leaf Green", argb = 0xFF6FB07F.toInt()),
            PaletteRgb(id = 3, name = "Berry Red", argb = 0xFFD95B6A.toInt()),
            PaletteRgb(id = 4, name = "Lake Blue", argb = 0xFF5FA8D3.toInt())
        )

        val selected = ImageImportCore.selectBestPaletteSubset(
            grid = grid,
            palette = palette,
            maxColorCount = 2
        )

        assertEquals(listOf(3, 4), selected.map { it.id })
    }

    @Test
    fun generateAdaptiveTemplate_usesAdaptiveSubsetInsteadOfPalettePrefix() {
        val rawImage = RawImage(
            width = 2,
            height = 2,
            pixels = intArrayOf(
                0xFFD95B6A.toInt(), 0xFF5FA8D3.toInt(),
                0xFFD95B6A.toInt(), 0xFF5FA8D3.toInt()
            )
        )
        val palette = listOf(
            PaletteRgb(id = 10, name = "Warm Yellow", argb = 0xFFF2C14E.toInt()),
            PaletteRgb(id = 20, name = "Leaf Green", argb = 0xFF6FB07F.toInt()),
            PaletteRgb(id = 30, name = "Berry Red", argb = 0xFFD95B6A.toInt()),
            PaletteRgb(id = 40, name = "Lake Blue", argb = 0xFF5FA8D3.toInt())
        )

        val result = ImageImportCore.generateAdaptiveTemplate(
            image = rawImage,
            targetWidth = 2,
            targetHeight = 2,
            palette = palette,
            maxColorCount = 2
        )

        assertEquals(listOf(30, 40), result.selectedPalette.map { it.id })
        assertEquals(listOf(30, 40, 30, 40), result.colorIds)
        assertEquals(mapOf(30 to 2, 40 to 2), result.usage)
    }

    @Test
    fun generateAdaptiveTemplate_canApplyDitheringAfterPaletteSelection() {
        val rawImage = RawImage(
            width = 2,
            height = 2,
            pixels = intArrayOf(
                0xFF808080.toInt(), 0xFF808080.toInt(),
                0xFF808080.toInt(), 0xFF808080.toInt()
            )
        )
        val palette = listOf(
            PaletteRgb(id = 10, name = "Black", argb = 0xFF000000.toInt()),
            PaletteRgb(id = 20, name = "White", argb = 0xFFFFFFFF.toInt())
        )

        val result = ImageImportCore.generateAdaptiveTemplate(
            image = rawImage,
            targetWidth = 2,
            targetHeight = 2,
            palette = palette,
            maxColorCount = 2,
            useDithering = true
        )

        assertEquals(listOf(10, 20), result.selectedPalette.map { it.id })
        assertEquals(listOf(20, 10, 10, 20), result.colorIds)
        assertEquals(mapOf(10 to 2, 20 to 2), result.usage)
    }

    @Test
    fun cropToSquare_defaultsToCenteredSquareRegion() {
        val rawImage = RawImage(
            width = 4,
            height = 2,
            pixels = intArrayOf(
                0, 1, 2, 3,
                4, 5, 6, 7
            )
        )

        val cropped = ImageImportCore.cropToSquare(rawImage)

        assertEquals(2, cropped.width)
        assertEquals(2, cropped.height)
        assertEquals(listOf(1, 2, 5, 6), cropped.pixels.toList())
    }

    @Test
    fun cropToSquare_appliesZoomAndBias() {
        val rawImage = RawImage(
            width = 4,
            height = 4,
            pixels = intArrayOf(
                0, 1, 2, 3,
                4, 5, 6, 7,
                8, 9, 10, 11,
                12, 13, 14, 15
            )
        )

        val cropped = ImageImportCore.cropToSquare(
            image = rawImage,
            cropSpec = CropSpec(
                zoom = 2f,
                horizontalBias = 1f,
                verticalBias = 1f
            )
        )

        assertEquals(listOf(10, 11, 14, 15), cropped.pixels.toList())
    }
}
