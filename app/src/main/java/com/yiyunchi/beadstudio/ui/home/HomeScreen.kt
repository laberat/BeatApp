package com.yiyunchi.beadstudio.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yiyunchi.beadstudio.R
import com.yiyunchi.beadstudio.data.model.ProjectStatus
import com.yiyunchi.beadstudio.data.model.ProjectSummary
import com.yiyunchi.beadstudio.ui.editor.EditorRoute
import com.yiyunchi.beadstudio.ui.importer.ImportRoute
import com.yiyunchi.beadstudio.ui.theme.BeadStudioTheme

private val defaultGridSizes = listOf(16, 32, 48)

private sealed interface AppDestination {
    data object Home : AppDestination
    data class Editor(val projectId: String) : AppDestination
    data object Import : AppDestination
}

@Composable
fun BeadStudioApp() {
    var destination by remember { mutableStateOf<AppDestination>(AppDestination.Home) }

    when (val currentDestination = destination) {
        AppDestination.Home -> {
            HomeRoute(
                onOpenProject = { projectId ->
                    destination = AppDestination.Editor(projectId)
                },
                onImportImageClick = {
                    destination = AppDestination.Import
                }
            )
        }

        is AppDestination.Editor -> {
            EditorRoute(
                projectId = currentDestination.projectId,
                onBack = { destination = AppDestination.Home }
            )
        }

        AppDestination.Import -> {
            ImportRoute(
                onBack = { destination = AppDestination.Home },
                onProjectCreated = { projectId ->
                    destination = AppDestination.Editor(projectId)
                }
            )
        }
    }
}

@Composable
private fun HomeRoute(
    onOpenProject: (String) -> Unit,
    onImportImageClick: () -> Unit,
    viewModel: HomeViewModel = viewModel()
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showCreateDialog by rememberSaveable { mutableStateOf(false) }
    var projectPendingDelete by remember { mutableStateOf<ProjectSummary?>(null) }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        HomeScreen(
            uiState = uiState,
            modifier = Modifier.padding(innerPadding),
            onCreateProjectClick = { showCreateDialog = true },
            onImportImageClick = onImportImageClick,
            onRoadmapClick = viewModel::showRoadmapMessage,
            onDeleteProjectClick = { project ->
                projectPendingDelete = project
            },
            onOpenProjectClick = onOpenProject
        )
    }

    if (showCreateDialog) {
        CreateProjectDialog(
            onDismiss = { showCreateDialog = false },
            onConfirm = { name, gridSize ->
                viewModel.createProject(name, gridSize)
                showCreateDialog = false
            }
        )
    }

    projectPendingDelete?.let { project ->
        DeleteProjectDialog(
            projectName = project.name,
            onDismiss = { projectPendingDelete = null },
            onConfirm = {
                viewModel.deleteProject(project.id)
                projectPendingDelete = null
            }
        )
    }
}

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onCreateProjectClick: () -> Unit,
    onImportImageClick: () -> Unit,
    onRoadmapClick: () -> Unit,
    onDeleteProjectClick: (ProjectSummary) -> Unit,
    onOpenProjectClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFF9F3E6),
                        Color(0xFFE7F1ED),
                        Color(0xFFFDFCF8)
                    )
                )
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            HeroSection()
            StatusRow(uiState = uiState)
            EngineeringStatusCard(uiState = uiState)
            CreateProjectCard(
                onCreateProjectClick = onCreateProjectClick,
                onImportImageClick = onImportImageClick,
                onRoadmapClick = onRoadmapClick
            )
            ProjectListCard(
                projects = uiState.projects,
                isLoading = uiState.isLoading,
                onDeleteProjectClick = onDeleteProjectClick,
                onOpenProjectClick = onOpenProjectClick
            )
        }
    }
}

@Composable
private fun HeroSection() {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = Color(0xFFF4E3BF),
        tonalElevation = 2.dp,
        shadowElevation = 4.dp
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = stringResource(R.string.home_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF253127)
            )
            Text(
                text = stringResource(R.string.home_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFF37443A)
            )
        }
    }
}

@Composable
private fun StatusRow(uiState: HomeUiState) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        StatusCard(
            modifier = Modifier.weight(1f),
            label = stringResource(R.string.project_count_label),
            value = uiState.projectSummaryLabel
        )
        StatusCard(
            modifier = Modifier.weight(1f),
            label = stringResource(R.string.next_goal_label),
            value = uiState.nextActionHint
        )
    }
}

@Composable
private fun StatusCard(
    modifier: Modifier = Modifier,
    label: String,
    value: String
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFFEFBF5)
        ),
        shape = RoundedCornerShape(22.dp)
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = Color(0xFF6A6A5A)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1F2A22)
            )
        }
    }
}

@Composable
private fun EngineeringStatusCard(uiState: HomeUiState) {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F7F2))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "工程状态",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF21322A)
            )
            Text(
                text = uiState.storageStatusLabel,
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFF47574C)
            )
            Text(
                text = uiState.storageDetailLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF5A675E)
            )
            Text(
                text = uiState.storageCheckedAtLabel,
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF6A756D)
            )
            Text(
                text = uiState.agentStatusLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF5A675E)
            )
            Text(
                text = uiState.harnessStatusLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF5A675E)
            )
            Text(
                text = uiState.gatewayStatusLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF5A675E)
            )
            Text(
                text = uiState.fallbackStatusLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF5A675E)
            )
            Text(
                text = uiState.gatewayConfigStatusLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF5A675E)
            )
        }
    }
}

@Composable
private fun CreateProjectCard(
    onCreateProjectClick: () -> Unit,
    onImportImageClick: () -> Unit,
    onRoadmapClick: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "从这里开始做第一张拼豆图",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF21322A)
            )
            Text(
                text = "当前版本已经可以新建、编辑、导入、自动保存并导出 PNG。现在最适合直接做一张作品，把完整流程走通。",
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFF47574C)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onCreateProjectClick) {
                    Text(text = stringResource(R.string.primary_action))
                }
                OutlinedButton(onClick = onImportImageClick) {
                    Text(text = "导入图片")
                }
            }
            TextButton(onClick = onRoadmapClick) {
                Text(text = stringResource(R.string.secondary_action))
            }
            Text(
                text = "现在除了手工新建，也可以走“选图 -> 生成草稿 -> 进入编辑器微调”的导入路线。",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF6E746A)
            )
        }
    }
}

@Composable
private fun ProjectListCard(
    projects: List<ProjectSummary>,
    isLoading: Boolean,
    onDeleteProjectClick: (ProjectSummary) -> Unit,
    onOpenProjectClick: (String) -> Unit
) {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFCFAF4))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "作品草稿",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF21322A)
            )

            when {
                isLoading -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                projects.isEmpty() -> {
                    Text(
                        text = "还没有作品。先创建一个草稿，把作品管理链路跑通。",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color(0xFF5E6B61)
                    )
                }

                else -> {
                    projects.forEach { project ->
                        ProjectCard(
                            project = project,
                            onDeleteProjectClick = { onDeleteProjectClick(project) },
                            onOpenProjectClick = { onOpenProjectClick(project.id) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProjectCard(
    project: ProjectSummary,
    onDeleteProjectClick: () -> Unit,
    onOpenProjectClick: () -> Unit
) {
    Card(
        modifier = Modifier.clickable(onClick = onOpenProjectClick),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = project.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF1E2D26)
                )
                Text(
                    text = "画布尺寸 ${project.gridSize} x ${project.gridSize}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF5E6B61)
                )
                Text(
                    text = "最近更新 ${project.updatedAtLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF738076)
                )
                Text(
                    text = project.statusDescription,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF5F6C62)
                )
                Text(
                    text = "点整张卡片可快速打开",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF7B867D)
                )
            }

            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = project.statusLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = when (project.status) {
                        ProjectStatus.DRAFT -> Color(0xFF8A5A20)
                        ProjectStatus.READY -> Color(0xFF2F6A38)
                    }
                )
                TextButton(onClick = onOpenProjectClick) {
                    Text(text = project.primaryActionLabel)
                }
                TextButton(onClick = onDeleteProjectClick) {
                    Text(text = "删除")
                }
            }
        }
    }
}

@Composable
private fun DeleteProjectDialog(
    projectName: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = onConfirm) {
                Text(text = "确认删除")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "取消")
            }
        },
        title = {
            Text(text = "删除作品")
        },
        text = {
            Text(text = "将删除“$projectName”及其本地画布数据，这个操作不能撤销。")
        }
    )
}

@Composable
private fun CreateProjectDialog(
    onDismiss: () -> Unit,
    onConfirm: (String, Int) -> Unit
) {
    var projectName by rememberSaveable { mutableStateOf("") }
    var selectedGridSize by rememberSaveable { mutableStateOf(defaultGridSizes[0]) }
    val suggestedProjectName = HomeProjectPresets.defaultProjectName(selectedGridSize)

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(
                onClick = {
                    val normalizedName = projectName.trim().ifEmpty { suggestedProjectName }
                    onConfirm(normalizedName, selectedGridSize)
                }
            ) {
                Text(text = "创建并进入编辑器")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(text = "取消")
            }
        },
        title = {
            Text(text = "新建作品")
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = projectName,
                    onValueChange = { projectName = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("作品名称") },
                    placeholder = { Text("比如：草莓杯垫") },
                    supportingText = {
                        Text("留空时将使用：$suggestedProjectName")
                    },
                    singleLine = true
                )

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "选择画布尺寸",
                        style = MaterialTheme.typography.labelLarge
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        defaultGridSizes.forEach { size ->
                            val selected = size == selectedGridSize
                            if (selected) {
                                Button(onClick = { selectedGridSize = size }) {
                                    Text(text = "${size}x$size")
                                }
                            } else {
                                OutlinedButton(onClick = { selectedGridSize = size }) {
                                    Text(text = "${size}x$size")
                                }
                            }
                        }
                    }
                    Text(
                        text = HomeProjectPresets.gridSizeHint(selectedGridSize),
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color(0xFF647168)
                    )
                }
            }
        }
    )
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    BeadStudioTheme {
        HomeScreen(
            uiState = HomeUiState(
                projects = listOf(
                    ProjectSummary(
                        id = "1",
                        name = "草莓杯垫",
                        gridSize = 16,
                        status = ProjectStatus.DRAFT,
                        createdAt = 0L,
                        updatedAt = 1_745_350_000_000L
                    ),
                    ProjectSummary(
                        id = "2",
                        name = "海边小房子",
                        gridSize = 32,
                        status = ProjectStatus.READY,
                        createdAt = 0L,
                        updatedAt = 1_745_360_000_000L
                    )
                ),
                isLoading = false,
                storageStatusLabel = "存储：Room 已接管，本次无需导入旧数据",
                storageDetailLabel = "核对明细：旧元数据 2，旧画布文件 2，Room 项目 2",
                storageCheckedAtLabel = "最近检查：04-23 12:00",
                agentStatusLabel = "制作说明：提示词模拟版，无需密钥，Harness 已接通",
                harnessStatusLabel = "Harness：3/3 个默认样例通过",
                gatewayStatusLabel = "网关：模拟文本网关，不需要网络或密钥",
                fallbackStatusLabel = "回退：主链路失败时自动切回本地规则版",
                gatewayConfigStatusLabel = "配置：当前走模拟链路，目标模型 gpt-5.4-mini，预设 API https://api.openai.com/v1"
            ),
            onCreateProjectClick = {},
            onImportImageClick = {},
            onRoadmapClick = {},
            onDeleteProjectClick = {},
            onOpenProjectClick = {}
        )
    }
}
