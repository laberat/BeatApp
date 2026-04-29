package com.yiyunchi.beadstudio.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.yiyunchi.beadstudio.agent.guide.ProjectGuideHarnessHealthEvaluator
import com.yiyunchi.beadstudio.data.ProjectsRepository
import com.yiyunchi.beadstudio.data.appContainer
import com.yiyunchi.beadstudio.data.model.ProjectStatus
import com.yiyunchi.beadstudio.data.model.ProjectSummary
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HomeUiState(
    val projects: List<ProjectSummary> = emptyList(),
    val isLoading: Boolean = true,
    val storageStatusLabel: String = "存储：等待第一次检查",
    val storageDetailLabel: String = "核对明细：等待第一次检查",
    val storageCheckedAtLabel: String = "最近检查：等待第一次检查",
    val agentStatusLabel: String = "制作说明：等待装配",
    val harnessStatusLabel: String = "Harness：等待默认样例自检",
    val gatewayStatusLabel: String = "网关：等待装配",
    val fallbackStatusLabel: String = "回退：等待装配",
    val gatewayConfigStatusLabel: String = "配置：等待装配"
) {
    val draftProjectCount: Int
        get() = projects.count { it.status == ProjectStatus.DRAFT }

    val readyProjectCount: Int
        get() = projects.count { it.status == ProjectStatus.READY }

    val projectSummaryLabel: String
        get() = when {
            projects.isEmpty() -> "还没有草稿"
            readyProjectCount > 0 -> "$readyProjectCount 个可制作"
            else -> "${projects.size} 个待编辑"
        }

    val nextActionHint: String
        get() = when {
            projects.isEmpty() -> "先新建或导入一张作品"
            draftProjectCount > 0 -> "继续补齐草稿并导出 PNG"
            else -> "可以开始按统计准备材料"
        }
}

class HomeViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val repository: ProjectsRepository = application.appContainer.projectsRepository
    private val migrationMonitor = application.appContainer.projectsMigrationMonitor
    private val projectGuideGeneratorLabel = application.appContainer.projectGuideGeneratorLabel
    private val projectGuideGatewayLabel = application.appContainer.projectGuideGatewayLabel
    private val projectGuideFallbackLabel = application.appContainer.projectGuideFallbackLabel
    private val projectGuideConfigLabel = application.appContainer.projectGuideConfigLabel
    private val projectGuideGenerator = application.appContainer.projectGuideGenerator

    private val _uiState = MutableStateFlow(
        HomeUiState(
            agentStatusLabel = "制作说明：$projectGuideGeneratorLabel",
            gatewayStatusLabel = projectGuideGatewayLabel,
            fallbackStatusLabel = projectGuideFallbackLabel,
            gatewayConfigStatusLabel = projectGuideConfigLabel
        )
    )
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    private val _messages = MutableSharedFlow<String>()
    val messages: SharedFlow<String> = _messages.asSharedFlow()

    init {
        refreshProjects()
    }

    fun createProject(name: String, gridSize: Int) {
        viewModelScope.launch {
            runCatching {
                repository.createProject(name, gridSize)
            }.onSuccess { createdProject ->
                refreshProjectsInternal(showLoading = false)
                _messages.emit("已创建作品：${createdProject.name}（${gridSize}x$gridSize）")
            }.onFailure {
                _messages.emit(HomeStatusFormatter.createProjectFailureMessage())
            }
        }
    }

    fun deleteProject(projectId: String) {
        viewModelScope.launch {
            val deletedProjectName = _uiState.value.projects.firstOrNull { it.id == projectId }?.name
            runCatching {
                repository.deleteProject(projectId)
            }.onSuccess {
                refreshProjectsInternal(showLoading = false)
                if (deletedProjectName != null) {
                    _messages.emit("已删除作品：$deletedProjectName")
                }
            }.onFailure {
                _messages.emit(
                    HomeStatusFormatter.deleteProjectFailureMessage(
                        projectName = deletedProjectName
                    )
                )
            }
        }
    }

    fun showRoadmapMessage() {
        viewModelScope.launch {
            _messages.emit("当前规划已写入 ROADMAP.md、PRD.md、ARCHITECTURE.md 和 TECHNICAL_SOLUTION.md")
        }
    }

    private fun refreshProjects(showLoading: Boolean = true) {
        viewModelScope.launch {
            refreshProjectsInternal(showLoading = showLoading)
        }
    }

    private suspend fun refreshProjectsInternal(showLoading: Boolean = true) {
        if (showLoading) {
            _uiState.update { it.copy(isLoading = true) }
        }
        val previousProjects = _uiState.value.projects
        val projectsResult = runCatching { repository.listProjects() }
        val storageLabels = HomeStatusFormatter.storageStatusLabels(
            audit = migrationMonitor.latestAudit.value,
            report = migrationMonitor.latestReport.value
        )
        _uiState.update { currentState ->
            currentState.copy(
                projects = projectsResult.getOrElse { previousProjects },
                isLoading = false,
                storageStatusLabel = storageLabels.summaryLabel,
                storageDetailLabel = storageLabels.detailLabel,
                storageCheckedAtLabel = storageLabels.checkedAtLabel,
                agentStatusLabel = "制作说明：$projectGuideGeneratorLabel",
                gatewayStatusLabel = projectGuideGatewayLabel,
                fallbackStatusLabel = projectGuideFallbackLabel,
                gatewayConfigStatusLabel = projectGuideConfigLabel
            )
        }
        projectsResult.exceptionOrNull()?.let {
            _messages.emit(
                HomeStatusFormatter.projectsLoadFailureMessage(
                    hasCachedProjects = previousProjects.isNotEmpty()
                )
            )
        }
        val harnessHealth = runCatching {
            ProjectGuideHarnessHealthEvaluator.evaluate(projectGuideGenerator)
        }.getOrNull()
        _uiState.update { state ->
            state.copy(
                harnessStatusLabel = HomeStatusFormatter.harnessStatusLabel(harnessHealth)
            )
        }
        migrationMonitor.consumeUserVisibleSummary()?.let { summary ->
            _messages.emit(summary)
        }
    }
}
