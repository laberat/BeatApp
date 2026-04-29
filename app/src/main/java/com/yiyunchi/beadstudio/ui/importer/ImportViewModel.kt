package com.yiyunchi.beadstudio.ui.importer

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.yiyunchi.beadstudio.data.ProjectsRepository
import com.yiyunchi.beadstudio.data.appContainer
import com.yiyunchi.beadstudio.data.model.BeadColor
import com.yiyunchi.beadstudio.data.model.defaultBeadPalette
import com.yiyunchi.beadstudio.data.model.defaultPaletteRgb
import com.yiyunchi.beadstudio.importer.AndroidImageDecoder
import com.yiyunchi.beadstudio.importer.CropSpec
import com.yiyunchi.beadstudio.importer.ImageImportCore
import com.yiyunchi.beadstudio.importer.RawImage
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private val supportedGridSizes = listOf(16, 32, 48)
private val supportedColorLimits = listOf(3, 4, 5)

data class ImportUiState(
    val projectName: String = "",
    val targetGridSize: Int = supportedGridSizes.first(),
    val colorLimit: Int = supportedColorLimits.last(),
    val useDithering: Boolean = false,
    val activePaletteIds: List<Int> = defaultBeadPalette.map { it.id },
    val cropZoom: Float = 1f,
    val cropHorizontalBias: Float = 0f,
    val cropVerticalBias: Float = 0f,
    val previewBitmap: Bitmap? = null,
    val rawImage: RawImage? = null,
    val previewCells: List<Int> = emptyList(),
    val predictedUsage: Map<Int, Int> = emptyMap(),
    val isGenerating: Boolean = false
) {
    val hasImage: Boolean
        get() = rawImage != null

    val activePalette: List<BeadColor>
        get() = activePaletteIds.mapNotNull { activeId ->
            defaultBeadPalette.firstOrNull { it.id == activeId }
        }

    val mappingModeLabel: String
        get() = if (useDithering) "抖动映射" else "平滑映射"

    val mappingModeDescription: String
        get() = if (useDithering) {
            "更适合渐变和灰阶，但颗粒分布会更碎。"
        } else {
            "更适合保持大色块整洁，边缘更稳定。"
        }

    val activePaletteSummary: String
        get() = activePalette.joinToString("、") { beadColor -> beadColor.name }
            .ifBlank { "尚未选择色板" }

    val actualUsedColorCount: Int
        get() = predictedUsage.size

    val predictedTotalBeads: Int
        get() = predictedUsage.values.sum()

    val suggestedProjectName: String
        get() = ImportProjectNaming.defaultProjectName(targetGridSize)

    val cropSummaryLabel: String
        get() = buildString {
            append("缩放 ${"%.1f".format(cropZoom)}x")
            append("，取景 ")
            append(directionLabel(cropHorizontalBias, negative = "偏左", positive = "偏右"))
            append(" / ")
            append(directionLabel(cropVerticalBias, negative = "偏上", positive = "偏下"))
        }

    val cropSpec: CropSpec
        get() = CropSpec(
            zoom = cropZoom,
            horizontalBias = cropHorizontalBias,
            verticalBias = cropVerticalBias
        )

    private fun directionLabel(
        bias: Float,
        negative: String,
        positive: String
    ): String {
        return when {
            bias <= -0.33f -> negative
            bias >= 0.33f -> positive
            else -> "居中"
        }
    }
}

class ImportViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository: ProjectsRepository = application.appContainer.projectsRepository

    private val _uiState = MutableStateFlow(ImportUiState())
    val uiState: StateFlow<ImportUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    private val _createdProjectIds = MutableSharedFlow<String>()
    val createdProjectIds: SharedFlow<String> = _createdProjectIds.asSharedFlow()

    fun updateProjectName(name: String) {
        _uiState.update { it.copy(projectName = name) }
    }

    fun updateGridSize(gridSize: Int) {
        _uiState.update { it.copy(targetGridSize = gridSize) }
        refreshPreview()
    }

    fun updateColorLimit(colorLimit: Int) {
        _uiState.update { it.copy(colorLimit = colorLimit) }
        refreshPreview()
    }

    fun updateDitheringEnabled(useDithering: Boolean) {
        _uiState.update { it.copy(useDithering = useDithering) }
        refreshPreview()
    }

    fun updateCropZoom(cropZoom: Float) {
        _uiState.update { it.copy(cropZoom = cropZoom) }
        refreshPreview()
    }

    fun updateCropHorizontalBias(horizontalBias: Float) {
        _uiState.update { it.copy(cropHorizontalBias = horizontalBias) }
        refreshPreview()
    }

    fun updateCropVerticalBias(verticalBias: Float) {
        _uiState.update { it.copy(cropVerticalBias = verticalBias) }
        refreshPreview()
    }

    fun onImageSelected(uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val bitmap = AndroidImageDecoder.decodeBitmap(getApplication<Application>().contentResolver, uri)
                val rawImage = AndroidImageDecoder.toRawImage(bitmap)
                _uiState.update {
                    it.copy(
                        previewBitmap = bitmap,
                        rawImage = rawImage,
                        activePaletteIds = defaultBeadPalette.take(it.colorLimit).map { beadColor -> beadColor.id }
                    )
                }
                refreshPreview()
            }.onFailure {
                _messages.emit("读取图片失败，请换一张图片再试。")
            }
        }
    }

    fun createImportedProject() {
        val currentState = _uiState.value
        val rawImage = currentState.rawImage ?: return

        viewModelScope.launch {
            _uiState.update { it.copy(isGenerating = true) }
            runCatching {
                val gridSize = currentState.targetGridSize
                val generatedCells = currentState.previewCells.ifEmpty {
                    ImageImportCore.generateAdaptiveTemplate(
                        image = rawImage,
                        targetWidth = gridSize,
                        targetHeight = gridSize,
                        palette = defaultPaletteRgb,
                        maxColorCount = currentState.colorLimit,
                        cropSpec = currentState.cropSpec,
                        useDithering = currentState.useDithering
                    ).colorIds
                }
                repository.createProject(
                    name = currentState.projectName.ifBlank {
                        ImportProjectNaming.defaultProjectName(gridSize)
                    },
                    gridSize = gridSize,
                    initialCells = generatedCells
                )
            }.onSuccess { project ->
                _messages.emit("已根据图片生成草稿：${project.name}")
                _createdProjectIds.emit(project.id)
            }.onFailure {
                _messages.emit("生成草稿失败，请更换图片或重试。")
            }
            _uiState.update { it.copy(isGenerating = false) }
        }
    }

    private fun refreshPreview() {
        val currentState = _uiState.value
        val rawImage = currentState.rawImage ?: return
        val gridSize = currentState.targetGridSize
        val preview = ImageImportCore.generateAdaptiveTemplate(
            image = rawImage,
            targetWidth = gridSize,
            targetHeight = gridSize,
            palette = defaultPaletteRgb,
            maxColorCount = currentState.colorLimit,
            cropSpec = currentState.cropSpec,
            useDithering = currentState.useDithering
        )
        _uiState.update {
            it.copy(
                activePaletteIds = preview.selectedPalette.map { paletteColor -> paletteColor.id },
                previewCells = preview.colorIds,
                predictedUsage = preview.usage
            )
        }
    }
}
