package com.yiyunchi.beadstudio.ui.editor

import android.app.Application
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yiyunchi.beadstudio.agent.guide.ProjectGuideAgentOutput
import com.yiyunchi.beadstudio.data.model.BeadColor
import com.yiyunchi.beadstudio.data.model.EmptyCellColorId
import com.yiyunchi.beadstudio.data.model.ProjectStatus
import com.yiyunchi.beadstudio.data.model.ProjectSummary
import com.yiyunchi.beadstudio.data.model.defaultBeadPalette
import com.yiyunchi.beadstudio.ui.theme.BeadStudioTheme

@Composable
fun EditorRoute(
    projectId: String,
    onBack: () -> Unit
) {
    val application = LocalContext.current.applicationContext as Application
    val viewModel: EditorViewModel = viewModel(
        factory = EditorViewModelFactory(application, projectId)
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    EditorScreen(
        uiState = uiState,
        onBack = onBack,
        onSelectColor = viewModel::selectColor,
        onBeginEditGesture = viewModel::beginEditGesture,
        onCellClick = viewModel::paintCell,
        onEndEditGesture = viewModel::endEditGesture,
        onClearCanvas = viewModel::clearCanvas,
        onUndo = viewModel::undo,
        onRedo = viewModel::redo,
        onExportImage = viewModel::exportImage,
        onGenerateGuide = viewModel::generateGuide,
        snackbarHostState = snackbarHostState
    )
}

@Composable
fun EditorScreen(
    uiState: EditorUiState,
    onBack: () -> Unit,
    onSelectColor: (Int) -> Unit,
    onBeginEditGesture: () -> Unit,
    onCellClick: (Int) -> Unit,
    onEndEditGesture: () -> Unit,
    onClearCanvas: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onExportImage: () -> Unit,
    onGenerateGuide: () -> Unit,
    snackbarHostState: SnackbarHostState
) {
    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFF7F1E7),
                            Color(0xFFF5F8F2),
                            Color(0xFFFFFFFF)
                        )
                    )
                )
                .padding(innerPadding)
        ) {
            if (uiState.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    EditorHeader(
                        title = uiState.headerTitle,
                        statusLabel = uiState.headerStatusLabel,
                        canvasSummaryLabel = uiState.canvasSummaryLabel,
                        autosaveHint = uiState.autosaveHint,
                        onBack = onBack,
                        onClearCanvas = onClearCanvas,
                        canClearCanvas = uiState.canClearCanvas,
                        canUndo = uiState.canUndo,
                        canRedo = uiState.canRedo,
                        onUndo = onUndo,
                        onRedo = onRedo,
                        onExportImage = onExportImage,
                        isExporting = uiState.isExporting,
                        canExportImage = uiState.canExportImage,
                        onGenerateGuide = onGenerateGuide,
                        canGenerateGuide = uiState.canGenerateGuide,
                        isGeneratingGuide = uiState.isGeneratingGuide
                    )
                    PaletteCard(
                        selectedColorId = uiState.selectedColorId,
                        onSelectColor = onSelectColor
                    )
                    CanvasCard(
                        uiState = uiState,
                        onBeginEditGesture = onBeginEditGesture,
                        onCellClick = onCellClick,
                        onEndEditGesture = onEndEditGesture
                    )
                    StatisticsCard(cells = uiState.cells)
                    GuideCard(
                        guideOutput = uiState.guideOutput,
                        canGenerateGuide = uiState.canGenerateGuide,
                        isGeneratingGuide = uiState.isGeneratingGuide,
                        onGenerateGuide = onGenerateGuide
                    )
                }
            }
        }
    }
}

@Composable
private fun EditorHeader(
    title: String,
    statusLabel: String,
    canvasSummaryLabel: String,
    autosaveHint: String,
    onBack: () -> Unit,
    onClearCanvas: () -> Unit,
    canClearCanvas: Boolean,
    canUndo: Boolean,
    canRedo: Boolean,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onExportImage: () -> Unit,
    isExporting: Boolean,
    canExportImage: Boolean,
    onGenerateGuide: () -> Unit,
    canGenerateGuide: Boolean,
    isGeneratingGuide: Boolean
) {
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = Color(0xFFE5EEDC),
        tonalElevation = 2.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onBack) {
                    Text(text = "返回作品列表")
                }
                TextButton(
                    onClick = onClearCanvas,
                    enabled = canClearCanvas
                ) {
                    Text(text = "清空画布")
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onUndo,
                    enabled = canUndo
                ) {
                    Text(text = "撤销")
                }
                Button(
                    onClick = onRedo,
                    enabled = canRedo
                ) {
                    Text(text = "重做")
                }
                Button(
                    onClick = onExportImage,
                    enabled = canExportImage
                ) {
                    if (isExporting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(text = "导出 PNG")
                    }
                }
                OutlinedButton(
                    onClick = onGenerateGuide,
                    enabled = canGenerateGuide
                ) {
                    if (isGeneratingGuide) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text(text = "制作说明")
                    }
                }
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF233126)
            )
            Text(
                text = canvasSummaryLabel,
                style = MaterialTheme.typography.bodyLarge,
                color = Color(0xFF425047)
            )
            Text(
                text = "当前状态：$statusLabel。$autosaveHint",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF5A675E)
            )
        }
    }
}

@Composable
private fun GuideCard(
    guideOutput: ProjectGuideAgentOutput?,
    canGenerateGuide: Boolean,
    isGeneratingGuide: Boolean,
    onGenerateGuide: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF2F6F0))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "制作准备说明",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "这条链路现在已经接入本地 Agent 样板和 Harness 校验，用来验证“确定性统计 -> 可读说明”的闭环。",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF57645B)
            )
            if (guideOutput == null) {
                Text(
                    text = "先生成一版说明，后面再决定接真实模型还是继续留在本地规则模式。",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFF5D695F)
                )
            } else {
                Text(
                    text = guideOutput.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = guideOutput.summary,
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFF435046)
                )
                Text(
                    text = "材料清单",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                guideOutput.materials.forEach { material ->
                    Text(
                        text = "${material.colorName} ${material.count} 颗",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                Text(
                    text = "建议步骤",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold
                )
                guideOutput.steps.forEachIndexed { index, step ->
                    Text(
                        text = "${index + 1}. $step",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                if (guideOutput.warnings.isNotEmpty()) {
                    Text(
                        text = "提醒",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        guideOutput.warnings.forEach { warning ->
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color(0xFFE3ECD8)
                            ) {
                                Text(
                                    text = warning,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }
            }
            OutlinedButton(
                onClick = onGenerateGuide,
                enabled = canGenerateGuide
            ) {
                if (isGeneratingGuide) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(text = if (guideOutput == null) "生成说明" else "重新生成说明")
                }
            }
        }
    }
}

@Composable
private fun PaletteCard(
    selectedColorId: Int,
    onSelectColor: (Int) -> Unit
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
                text = "调色板",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                defaultBeadPalette.forEach { beadColor ->
                    PaletteSwatch(
                        beadColor = beadColor,
                        isSelected = selectedColorId == beadColor.id,
                        onClick = { onSelectColor(beadColor.id) }
                    )
                }
                EraserSwatch(
                    isSelected = selectedColorId == EmptyCellColorId,
                    onClick = { onSelectColor(EmptyCellColorId) }
                )
            }
        }
    }
}

@Composable
private fun PaletteSwatch(
    beadColor: BeadColor,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(beadColor.color)
                .border(
                    width = if (isSelected) 3.dp else 1.dp,
                    color = if (isSelected) Color(0xFF1F2C24) else Color(0xFFD1D6CF),
                    shape = CircleShape
                )
                .clickable(onClick = onClick)
        )
        Text(
            text = beadColor.name,
            style = MaterialTheme.typography.labelSmall
        )
    }
}

@Composable
private fun EraserSwatch(
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(Color.White)
                .border(
                    width = if (isSelected) 3.dp else 1.dp,
                    color = if (isSelected) Color(0xFF1F2C24) else Color(0xFFD1D6CF),
                    shape = CircleShape
                )
                .clickable(onClick = onClick),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "擦")
        }
        Text(
            text = "橡皮擦",
            style = MaterialTheme.typography.labelSmall
        )
    }
}

@Composable
private fun CanvasCard(
    uiState: EditorUiState,
    onBeginEditGesture: () -> Unit,
    onCellClick: (Int) -> Unit,
    onEndEditGesture: () -> Unit
) {
    var zoom by rememberSaveable { mutableFloatStateOf(1f) }
    var panX by rememberSaveable { mutableFloatStateOf(0f) }
    var panY by rememberSaveable { mutableFloatStateOf(0f) }
    var isPanMode by rememberSaveable { mutableStateOf(false) }

    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFEFB))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "网格画布",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "支持绘制模式与移动画布模式切换。缩放后可以拖动画布查看细节，当前也可以直接导出 PNG。",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF57645B)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val drawModeSelected = !isPanMode
                if (drawModeSelected) {
                    Button(onClick = { isPanMode = false }) {
                        Text(text = "绘制模式")
                    }
                } else {
                    androidx.compose.material3.OutlinedButton(onClick = { isPanMode = false }) {
                        Text(text = "绘制模式")
                    }
                }

                if (isPanMode) {
                    Button(onClick = { isPanMode = true }) {
                        Text(text = "移动模式")
                    }
                } else {
                    androidx.compose.material3.OutlinedButton(onClick = { isPanMode = true }) {
                        Text(text = "移动模式")
                    }
                }
            }
            Text(
                text = "当前视图：${if (isPanMode) "移动模式" else "绘制模式"}，缩放 ${"%.1f".format(zoom)}x。",
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF5A675E)
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "缩放 ${"%.1f".format(zoom)}x",
                    style = MaterialTheme.typography.labelLarge
                )
                TextButton(
                    onClick = {
                        zoom = 1f
                        panX = 0f
                        panY = 0f
                    }
                ) {
                    Text(text = "重置视图")
                }
            }
            androidx.compose.material3.Slider(
                value = zoom,
                onValueChange = { nextZoom ->
                    zoom = nextZoom
                },
                valueRange = 1f..4f
            )

            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth()
            ) {
                val canvasSize = maxWidth
                val density = LocalDensity.current
                val canvasSizePx = with(density) { canvasSize.toPx() }
                val clampedPanX = clampCanvasPan(
                    pan = panX,
                    canvasSizePx = canvasSizePx,
                    zoom = zoom
                )
                val clampedPanY = clampCanvasPan(
                    pan = panY,
                    canvasSizePx = canvasSizePx,
                    zoom = zoom
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(canvasSize)
                        .clip(RoundedCornerShape(18.dp))
                        .border(1.dp, Color(0xFFD8DDD7), RoundedCornerShape(18.dp))
                        .background(Color.White)
                        .pointerInput(uiState.gridSize, canvasSizePx, zoom, clampedPanX, clampedPanY, isPanMode) {
                            if (!isPanMode) {
                                detectTapGestures { offset ->
                                    onBeginEditGesture()
                                    cellIndexAtViewportPosition(
                                        x = offset.x,
                                        y = offset.y,
                                        canvasSizePx = canvasSizePx,
                                        gridSize = uiState.gridSize,
                                        zoom = zoom,
                                        panX = clampedPanX,
                                        panY = clampedPanY
                                    )?.let(onCellClick)
                                    onEndEditGesture()
                                }
                            }
                        }
                        .pointerInput(uiState.gridSize, canvasSizePx, zoom, clampedPanX, clampedPanY, isPanMode) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    if (isPanMode) return@detectDragGestures

                                    onBeginEditGesture()
                                    cellIndexAtViewportPosition(
                                        x = offset.x,
                                        y = offset.y,
                                        canvasSizePx = canvasSizePx,
                                        gridSize = uiState.gridSize,
                                        zoom = zoom,
                                        panX = clampedPanX,
                                        panY = clampedPanY
                                    )?.let(onCellClick)
                                },
                                onDrag = { change, dragAmount ->
                                    change.consume()
                                    if (isPanMode) {
                                        panX = clampCanvasPan(
                                            pan = clampedPanX + dragAmount.x,
                                            canvasSizePx = canvasSizePx,
                                            zoom = zoom
                                        )
                                        panY = clampCanvasPan(
                                            pan = clampedPanY + dragAmount.y,
                                            canvasSizePx = canvasSizePx,
                                            zoom = zoom
                                        )
                                    } else {
                                        cellIndexAtViewportPosition(
                                            x = change.position.x,
                                            y = change.position.y,
                                            canvasSizePx = canvasSizePx,
                                            gridSize = uiState.gridSize,
                                            zoom = zoom,
                                            panX = clampedPanX,
                                            panY = clampedPanY
                                        )?.let(onCellClick)
                                    }
                                },
                                onDragEnd = {
                                    if (!isPanMode) {
                                        onEndEditGesture()
                                    }
                                },
                                onDragCancel = {
                                    if (!isPanMode) {
                                        onEndEditGesture()
                                    }
                                }
                            )
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        if (uiState.gridSize <= 0) return@Canvas

                        val cellSize = (size.width * zoom) / uiState.gridSize
                        uiState.cells.forEachIndexed { index, colorId ->
                            val row = index / uiState.gridSize
                            val column = index % uiState.gridSize
                            val topLeft = Offset(
                                x = clampedPanX + column * cellSize,
                                y = clampedPanY + row * cellSize
                            )
                            val cellColor = defaultBeadPalette.firstOrNull { it.id == colorId }?.color
                                ?: Color(0xFFF9F7F1)
                            drawRect(
                                color = cellColor,
                                topLeft = topLeft,
                                size = Size(cellSize, cellSize)
                            )
                            drawRect(
                                color = Color(0xFFE5E7E2),
                                topLeft = topLeft,
                                size = Size(cellSize, cellSize),
                                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatisticsCard(cells: List<Int>) {
    val counts = defaultBeadPalette.mapNotNull { beadColor ->
        val count = cells.count { it == beadColor.id }
        if (count == 0) null else beadColor to count
    }
    val totalCount = counts.sumOf { (_, count) -> count }

    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFF6F4EE))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "颜色统计",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            if (counts.isEmpty()) {
                Text(
                    text = "还没有上色。先选一个颜色点几格，统计就会出现。",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFF5D695F)
                )
            } else {
                Text(
                    text = "当前共使用 $totalCount 颗拼豆。",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color(0xFF566257)
                )
                counts.forEach { (beadColor, count) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(16.dp)
                                    .clip(CircleShape)
                                    .background(beadColor.color)
                            )
                            Text(
                                text = beadColor.name,
                                style = MaterialTheme.typography.bodyLarge
                            )
                        }
                        Text(
                            text = "$count 颗",
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun EditorScreenPreview() {
    BeadStudioTheme {
        EditorScreen(
            uiState = EditorUiState(
                project = ProjectSummary(
                    id = "1",
                    name = "草莓杯垫",
                    gridSize = 8,
                    status = ProjectStatus.READY,
                    createdAt = 0L,
                    updatedAt = 0L
                ),
                cells = List(64) { index ->
                    when {
                        index % 5 == 0 -> 0
                        index % 7 == 0 -> 1
                        else -> EmptyCellColorId
                    }
                },
                isLoading = false
            ),
            onBack = {},
            onSelectColor = {},
            onBeginEditGesture = {},
            onCellClick = {},
            onEndEditGesture = {},
            onClearCanvas = {},
            onUndo = {},
            onRedo = {},
            onExportImage = {},
            onGenerateGuide = {},
            snackbarHostState = SnackbarHostState()
        )
    }
}
