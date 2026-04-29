package com.yiyunchi.beadstudio.ui.editor

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.yiyunchi.beadstudio.agent.guide.ProjectGuideAgentOutput
import com.yiyunchi.beadstudio.agent.guide.ProjectGuideHarness
import com.yiyunchi.beadstudio.agent.guide.ProjectGuideInputFactory
import com.yiyunchi.beadstudio.data.ProjectsRepository
import com.yiyunchi.beadstudio.data.appContainer
import com.yiyunchi.beadstudio.data.model.EditorProject
import com.yiyunchi.beadstudio.data.model.EmptyCellColorId
import com.yiyunchi.beadstudio.data.model.ProjectSummary
import com.yiyunchi.beadstudio.data.model.defaultBeadPalette
import com.yiyunchi.beadstudio.export.AndroidProjectImageExporter
import com.yiyunchi.beadstudio.export.ProjectExportRenderer
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class EditorUiState(
    val project: ProjectSummary? = null,
    val cells: List<Int> = emptyList(),
    val selectedColorId: Int = defaultBeadPalette.first().id,
    val isLoading: Boolean = true,
    val isExporting: Boolean = false,
    val isGeneratingGuide: Boolean = false,
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val guideOutput: ProjectGuideAgentOutput? = null,
    val loadFailureHint: String? = null
) {
    val headerTitle: String
        get() = project?.name ?: "作品暂时不可用"

    val headerStatusLabel: String
        get() = project?.statusLabel ?: "加载失败"

    val gridSize: Int
        get() = project?.gridSize ?: 0

    val totalCellCount: Int
        get() = cells.size

    val filledCellCount: Int
        get() = cells.count { it != EmptyCellColorId }

    val canClearCanvas: Boolean
        get() = filledCellCount > 0

    val canExportImage: Boolean
        get() = !isLoading && !isExporting && project != null && cells.isNotEmpty()

    val canGenerateGuide: Boolean
        get() = !isLoading && project != null && filledCellCount > 0 && !isGeneratingGuide

    val canvasSummaryLabel: String
        get() = when {
            isLoading -> "正在加载作品..."
            project == null -> loadFailureHint ?: EditorStatusFormatter.loadFailureHint
            else -> "画布 ${gridSize} x ${gridSize}，当前已填 ${filledCellCount} 格，状态 ${project.statusLabel}。"
        }

    val autosaveHint: String
        get() = when {
            isLoading -> "正在加载作品..."
            project == null -> "当前无法编辑、生成说明或导出 PNG，请先返回作品列表后重试。"
            else -> "修改会自动保存到本地，导出 PNG 可用于分享或打印。"
        }
}

class EditorViewModel(
    application: Application,
    private val projectId: String
) : AndroidViewModel(application) {

    private val repository: ProjectsRepository = application.appContainer.projectsRepository
    private val imageExporter = AndroidProjectImageExporter(application)
    private val projectGuideAgent = application.appContainer.projectGuideGenerator
    private var history = EditorHistory()

    private val _uiState = MutableStateFlow(EditorUiState())
    val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()
    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        loadProject()
    }

    fun selectColor(colorId: Int) {
        _uiState.update { it.copy(selectedColorId = colorId) }
    }

    fun beginEditGesture() {
        history = history.beginGesture(_uiState.value.cells)
        syncHistoryFlags()
    }

    fun paintCell(index: Int) {
        val currentState = _uiState.value
        if (index !in currentState.cells.indices) return
        if (currentState.cells[index] == currentState.selectedColorId) return

        val updatedCells = currentState.cells.toMutableList().apply {
            this[index] = currentState.selectedColorId
        }
        _uiState.update { it.copy(cells = updatedCells) }
    }

    fun endEditGesture() {
        val currentCells = _uiState.value.cells
        val updatedHistory = history.commitGesture(currentCells)
        if (updatedHistory == history) {
            history = updatedHistory
            syncHistoryFlags()
            return
        }

        history = updatedHistory
        syncHistoryFlags()
        persistCells(currentCells)
    }

    fun clearCanvas() {
        val currentState = _uiState.value
        if (currentState.cells.isEmpty() || !currentState.canClearCanvas) return

        history = history.beginGesture(currentState.cells)
        val clearedCells = List(currentState.cells.size) { EmptyCellColorId }
        _uiState.update { it.copy(cells = clearedCells) }
        history = history.commitGesture(clearedCells)
        syncHistoryFlags()
        persistCells(clearedCells)
    }

    fun undo() {
        val result = history.undo(_uiState.value.cells) ?: return
        history = result.history
        _uiState.update { it.copy(cells = result.cells) }
        syncHistoryFlags()
        persistCells(result.cells)
    }

    fun redo() {
        val result = history.redo(_uiState.value.cells) ?: return
        history = result.history
        _uiState.update { it.copy(cells = result.cells) }
        syncHistoryFlags()
        persistCells(result.cells)
    }

    fun exportImage() {
        val currentState = _uiState.value
        val project = currentState.project ?: return
        if (!currentState.canExportImage) return

        viewModelScope.launch {
            _uiState.update { it.copy(isExporting = true) }
            runCatching {
                val renderedImage = ProjectExportRenderer.render(
                    cells = currentState.cells,
                    gridSize = project.gridSize
                )
                imageExporter.exportPng(
                    projectName = project.name,
                    renderedImage = renderedImage
                )
            }.onSuccess { outputFile ->
                _messages.emit("已导出 PNG：${outputFile.absolutePath}")
            }.onFailure {
                _messages.emit("导出失败，请稍后重试。")
            }
            _uiState.update { it.copy(isExporting = false) }
        }
    }

    fun generateGuide() {
        val currentState = _uiState.value
        val project = currentState.project ?: return
        if (!currentState.canGenerateGuide) return

        viewModelScope.launch {
            _uiState.update { it.copy(isGeneratingGuide = true) }
            runCatching {
                val guideInput = ProjectGuideInputFactory.fromEditorProject(
                    editorProject = EditorProject(
                        summary = project,
                        cells = currentState.cells
                    ),
                    palette = defaultBeadPalette
                )
                val guideOutput = projectGuideAgent.generate(guideInput)
                val harnessResult = ProjectGuideHarness.evaluate(guideInput, guideOutput)
                if (!harnessResult.isPassing) {
                    throw GuideValidationException(harnessResult.issues.first().message)
                }
                guideOutput
            }.onSuccess { guideOutput ->
                _uiState.update {
                    it.copy(
                        guideOutput = guideOutput,
                        isGeneratingGuide = false
                    )
                }
                _messages.emit("已生成制作准备说明")
            }.onFailure { throwable ->
                _uiState.update { it.copy(isGeneratingGuide = false) }
                val message = when (throwable) {
                    is GuideValidationException ->
                        EditorStatusFormatter.guideValidationFailureMessage(
                            issueMessage = throwable.message.orEmpty()
                        )

                    else -> EditorStatusFormatter.guideUnexpectedFailureMessage()
                }
                _messages.emit(message)
            }
        }
    }

    private fun loadProject() {
        viewModelScope.launch {
            runCatching {
                repository.loadEditorProject(projectId)
            }.onSuccess { editorProject ->
                history = history.reset()
                if (editorProject == null) {
                    _uiState.update {
                        it.copy(
                            project = null,
                            cells = emptyList(),
                            isLoading = false,
                            guideOutput = null,
                            canUndo = false,
                            canRedo = false,
                            loadFailureHint = EditorStatusFormatter.missingProjectHint
                        )
                    }
                    _messages.emit(EditorStatusFormatter.missingProjectMessage())
                } else {
                    _uiState.update {
                        it.copy(
                            project = editorProject.summary,
                            cells = editorProject.cells,
                            isLoading = false,
                            guideOutput = null,
                            canUndo = false,
                            canRedo = false,
                            loadFailureHint = null
                        )
                    }
                }
            }.onFailure {
                history = history.reset()
                _uiState.update {
                    it.copy(
                        project = null,
                        cells = emptyList(),
                        isLoading = false,
                        guideOutput = null,
                        canUndo = false,
                        canRedo = false,
                        loadFailureHint = EditorStatusFormatter.loadFailureHint
                    )
                }
                _messages.emit(EditorStatusFormatter.loadFailureMessage())
            }
        }
    }

    private fun persistCells(cells: List<Int>) {
        viewModelScope.launch {
            runCatching {
                repository.updateProjectCells(projectId, cells)
            }.onSuccess { updatedProject ->
                if (updatedProject != null) {
                    _uiState.update { state ->
                        state.copy(
                            project = updatedProject,
                            guideOutput = null,
                            loadFailureHint = null
                        )
                    }
                } else {
                    _messages.emit(EditorStatusFormatter.missingProjectSaveMessage())
                }
            }.onFailure {
                _messages.emit(EditorStatusFormatter.saveFailureMessage())
            }
        }
    }

    private fun syncHistoryFlags() {
        _uiState.update {
            it.copy(
                canUndo = history.canUndo,
                canRedo = history.canRedo
            )
        }
    }
}

private class GuideValidationException(
    message: String
) : RuntimeException(message)

class EditorViewModelFactory(
    private val application: Application,
    private val projectId: String
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return EditorViewModel(application, projectId) as T
    }
}
