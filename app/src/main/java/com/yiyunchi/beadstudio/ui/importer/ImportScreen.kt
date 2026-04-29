package com.yiyunchi.beadstudio.ui.importer

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.GetContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.yiyunchi.beadstudio.data.model.defaultBeadPalette
import com.yiyunchi.beadstudio.ui.theme.BeadStudioTheme

private val importGridSizes = listOf(16, 32, 48)
private val importColorLimits = listOf(3, 4, 5)

@Composable
fun ImportRoute(
    onBack: () -> Unit,
    onProjectCreated: (String) -> Unit,
    viewModel: ImportViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = GetContent()
    ) { uri: Uri? ->
        uri?.let(viewModel::onImageSelected)
    }

    LaunchedEffect(viewModel) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.createdProjectIds.collect { projectId ->
            onProjectCreated(projectId)
        }
    }

    ImportScreen(
        uiState = uiState,
        onBack = onBack,
        onPickImageClick = { imagePickerLauncher.launch("image/*") },
        onProjectNameChange = viewModel::updateProjectName,
        onGridSizeChange = viewModel::updateGridSize,
        onColorLimitChange = viewModel::updateColorLimit,
        onDitheringEnabledChange = viewModel::updateDitheringEnabled,
        onCropZoomChange = viewModel::updateCropZoom,
        onCropHorizontalBiasChange = viewModel::updateCropHorizontalBias,
        onCropVerticalBiasChange = viewModel::updateCropVerticalBias,
        onGenerateClick = viewModel::createImportedProject,
        snackbarHostState = snackbarHostState
    )
}

@Composable
fun ImportScreen(
    uiState: ImportUiState,
    onBack: () -> Unit,
    onPickImageClick: () -> Unit,
    onProjectNameChange: (String) -> Unit,
    onGridSizeChange: (Int) -> Unit,
    onColorLimitChange: (Int) -> Unit,
    onDitheringEnabledChange: (Boolean) -> Unit,
    onCropZoomChange: (Float) -> Unit,
    onCropHorizontalBiasChange: (Float) -> Unit,
    onCropVerticalBiasChange: (Float) -> Unit,
    onGenerateClick: () -> Unit,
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
                            Color(0xFFE8F1EA),
                            Color(0xFFFFFFFF)
                        )
                    )
                )
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = Color(0xFFE7E7D9)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TextButton(
                            onClick = onBack,
                            modifier = Modifier.align(Alignment.Start)
                        ) {
                            Text(text = "返回作品列表")
                        }
                        Text(
                            text = "图片导入",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF263126)
                        )
                        Text(
                            text = "先选一张图，控制网格尺寸和颜色数量，再生成一个可继续微调的拼豆草稿。",
                            style = MaterialTheme.typography.bodyLarge,
                            color = Color(0xFF4A564D)
                        )
                    }
                }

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
                            text = "导入设置",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        OutlinedTextField(
                            value = uiState.projectName,
                            onValueChange = onProjectNameChange,
                            modifier = Modifier.fillMaxWidth(),
                            label = { Text("作品名称") },
                            placeholder = { Text(uiState.suggestedProjectName) },
                            supportingText = {
                                Text("留空时将自动使用：${uiState.suggestedProjectName}")
                            },
                            singleLine = true
                        )
                        Text(
                            text = "目标网格尺寸",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            importGridSizes.forEach { gridSize ->
                                val selected = uiState.targetGridSize == gridSize
                                if (selected) {
                                    Button(onClick = { onGridSizeChange(gridSize) }) {
                                        Text(text = "${gridSize}x$gridSize")
                                    }
                                } else {
                                    OutlinedButton(onClick = { onGridSizeChange(gridSize) }) {
                                        Text(text = "${gridSize}x$gridSize")
                                    }
                                }
                            }
                        }
                        Text(
                            text = "颜色数量上限",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            importColorLimits.forEach { colorLimit ->
                                val selected = uiState.colorLimit == colorLimit
                                if (selected) {
                                    Button(onClick = { onColorLimitChange(colorLimit) }) {
                                        Text(text = "$colorLimit 色")
                                    }
                                } else {
                                    OutlinedButton(onClick = { onColorLimitChange(colorLimit) }) {
                                        Text(text = "$colorLimit 色")
                                    }
                                }
                            }
                        }
                        Text(
                            text = "颜色映射模式",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            val smoothSelected = !uiState.useDithering
                            if (smoothSelected) {
                                Button(onClick = { onDitheringEnabledChange(false) }) {
                                    Text(text = "平滑")
                                }
                            } else {
                                OutlinedButton(onClick = { onDitheringEnabledChange(false) }) {
                                    Text(text = "平滑")
                                }
                            }

                            val ditherSelected = uiState.useDithering
                            if (ditherSelected) {
                                Button(onClick = { onDitheringEnabledChange(true) }) {
                                    Text(text = "抖动")
                                }
                            } else {
                                OutlinedButton(onClick = { onDitheringEnabledChange(true) }) {
                                    Text(text = "抖动")
                                }
                            }
                        }
                        Text(
                            text = "当前模式：${uiState.mappingModeLabel}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF5C665E)
                        )
                        Text(
                            text = uiState.mappingModeDescription,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF6A746C)
                        )
                        if (uiState.hasImage) {
                            Text(
                                text = "已自动选择：${uiState.activePaletteSummary}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF4D5A51)
                            )
                            Text(
                                text = "当前预计会实际使用 ${uiState.actualUsedColorCount} 色，共 ${uiState.predictedTotalBeads} 颗。",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF4D5A51)
                            )
                        }
                        Text(
                            text = "裁剪缩放 ${"%.1f".format(uiState.cropZoom)}x",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Slider(
                            value = uiState.cropZoom,
                            onValueChange = onCropZoomChange,
                            valueRange = 1f..3f
                        )
                        Text(
                            text = "横向偏移 ${"%.2f".format(uiState.cropHorizontalBias)}",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Slider(
                            value = uiState.cropHorizontalBias,
                            onValueChange = onCropHorizontalBiasChange,
                            valueRange = -1f..1f
                        )
                        Text(
                            text = "纵向偏移 ${"%.2f".format(uiState.cropVerticalBias)}",
                            style = MaterialTheme.typography.labelLarge
                        )
                        Slider(
                            value = uiState.cropVerticalBias,
                            onValueChange = onCropVerticalBiasChange,
                            valueRange = -1f..1f
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(onClick = onPickImageClick) {
                                Text(text = if (uiState.hasImage) "重新选择图片" else "选择图片")
                            }
                            Button(
                                onClick = onGenerateClick,
                                enabled = uiState.hasImage && !uiState.isGenerating
                            ) {
                                if (uiState.isGenerating) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.height(18.dp),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Text(text = "生成草稿")
                                }
                            }
                        }
                    }
                }

                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFEFB))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "原图预览",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        if (uiState.previewBitmap == null) {
                            Text(
                                text = "还没有选择图片。先选一张图，再决定要压成 16x16、32x32 还是 48x48。",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color(0xFF59655B)
                            )
                        } else {
                            CropPreview(
                                bitmapWidth = uiState.previewBitmap.width,
                                bitmapHeight = uiState.previewBitmap.height,
                                cropZoom = uiState.cropZoom,
                                cropHorizontalBias = uiState.cropHorizontalBias,
                                cropVerticalBias = uiState.cropVerticalBias,
                                image = {
                                    Image(
                                        bitmap = uiState.previewBitmap.asImageBitmap(),
                                        contentDescription = "Selected image preview",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(220.dp)
                                    )
                                },
                                onCropHorizontalBiasChange = onCropHorizontalBiasChange,
                                onCropVerticalBiasChange = onCropVerticalBiasChange
                            )
                            Text(
                                text = "原图 ${uiState.rawImage?.width} x ${uiState.rawImage?.height}，将生成 ${uiState.targetGridSize} x ${uiState.targetGridSize}、最多 ${uiState.colorLimit} 色的拼豆草稿，当前使用 ${uiState.mappingModeLabel}。你可以用上面的裁剪参数改变取景区域。",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color(0xFF4A564D)
                            )
                            Text(
                                text = "当前取景摘要：${uiState.cropSummaryLabel}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFF5C665E)
                            )
                        }
                    }
                }

                Card(
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF9F7F1))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "网格结果预览",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        if (uiState.previewCells.isEmpty()) {
                            Text(
                                text = "选择图片后，这里会显示映射到当前拼豆色板的网格结果，你可以先看结果再决定是否生成草稿。",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color(0xFF5A645D)
                            )
                        } else {
                            ImportGridPreview(
                                cells = uiState.previewCells,
                                gridSize = uiState.targetGridSize
                            )
                        }
                    }
                }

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
                            text = "预计颜色统计",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        if (uiState.predictedUsage.isEmpty()) {
                            Text(
                                text = "选择图片后，这里会显示映射到当前拼豆色板的颗粒数量预估。",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color(0xFF5D695F)
                            )
                        } else {
                            Text(
                                text = "实际使用 ${uiState.actualUsedColorCount} 色，预计总计 ${uiState.predictedTotalBeads} 颗。",
                                style = MaterialTheme.typography.bodyLarge,
                                color = Color(0xFF566257)
                            )
                            uiState.activePalette.forEach { beadColor ->
                                val count = uiState.predictedUsage[beadColor.id] ?: return@forEach
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = beadColor.name)
                                    Text(text = "$count 颗")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CropPreview(
    bitmapWidth: Int,
    bitmapHeight: Int,
    cropZoom: Float,
    cropHorizontalBias: Float,
    cropVerticalBias: Float,
    image: @Composable () -> Unit,
    onCropHorizontalBiasChange: (Float) -> Unit,
    onCropVerticalBiasChange: (Float) -> Unit
) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(RoundedCornerShape(20.dp))
    ) {
        val density = LocalDensity.current
        val boxWidthPx = with(density) { maxWidth.toPx() }
        val boxHeightPx = with(density) { maxHeight.toPx() }
        val imageRect = computeDisplayedImageRect(
            boxWidth = boxWidthPx,
            boxHeight = boxHeightPx,
            imageWidth = bitmapWidth.toFloat(),
            imageHeight = bitmapHeight.toFloat()
        )
        val cropRect = computeCropRect(
            imageRect = imageRect,
            cropZoom = cropZoom,
            cropHorizontalBias = cropHorizontalBias,
            cropVerticalBias = cropVerticalBias
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(bitmapWidth, bitmapHeight, cropZoom, cropHorizontalBias, cropVerticalBias) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()

                        val maxOffsetX = (imageRect.width - cropRect.width).coerceAtLeast(0f)
                        val maxOffsetY = (imageRect.height - cropRect.height).coerceAtLeast(0f)

                        val currentLeft = cropRect.left - imageRect.left
                        val currentTop = cropRect.top - imageRect.top
                        val newLeft = (currentLeft + dragAmount.x).coerceIn(0f, maxOffsetX)
                        val newTop = (currentTop + dragAmount.y).coerceIn(0f, maxOffsetY)

                        val nextHorizontalBias = if (maxOffsetX == 0f) {
                            0f
                        } else {
                            ((newLeft / maxOffsetX) * 2f - 1f).coerceIn(-1f, 1f)
                        }
                        val nextVerticalBias = if (maxOffsetY == 0f) {
                            0f
                        } else {
                            ((newTop / maxOffsetY) * 2f - 1f).coerceIn(-1f, 1f)
                        }

                        onCropHorizontalBiasChange(nextHorizontalBias)
                        onCropVerticalBiasChange(nextVerticalBias)
                    }
                }
        ) {
            image()
            Canvas(modifier = Modifier.fillMaxSize()) {
                val overlayColor = Color(0x66000000)
                drawRect(
                    color = overlayColor,
                    topLeft = Offset.Zero,
                    size = Size(width = size.width, height = cropRect.top)
                )
                drawRect(
                    color = overlayColor,
                    topLeft = Offset(0f, cropRect.top),
                    size = Size(width = cropRect.left, height = cropRect.height)
                )
                drawRect(
                    color = overlayColor,
                    topLeft = Offset(cropRect.right, cropRect.top),
                    size = Size(width = size.width - cropRect.right, height = cropRect.height)
                )
                drawRect(
                    color = overlayColor,
                    topLeft = Offset(0f, cropRect.bottom),
                    size = Size(width = size.width, height = size.height - cropRect.bottom)
                )
                drawRect(
                    color = Color.White,
                    topLeft = cropRect.topLeft,
                    size = cropRect.size,
                    style = Stroke(width = 3f)
                )
            }
        }
    }
}

private fun computeDisplayedImageRect(
    boxWidth: Float,
    boxHeight: Float,
    imageWidth: Float,
    imageHeight: Float
): Rect {
    val imageAspectRatio = imageWidth / imageHeight
    val boxAspectRatio = boxWidth / boxHeight

    return if (imageAspectRatio > boxAspectRatio) {
        val displayedHeight = boxWidth / imageAspectRatio
        val top = (boxHeight - displayedHeight) / 2f
        Rect(
            left = 0f,
            top = top,
            right = boxWidth,
            bottom = top + displayedHeight
        )
    } else {
        val displayedWidth = boxHeight * imageAspectRatio
        val left = (boxWidth - displayedWidth) / 2f
        Rect(
            left = left,
            top = 0f,
            right = left + displayedWidth,
            bottom = boxHeight
        )
    }
}

private fun computeCropRect(
    imageRect: Rect,
    cropZoom: Float,
    cropHorizontalBias: Float,
    cropVerticalBias: Float
): Rect {
    val clampedZoom = cropZoom.coerceIn(1f, 3f)
    val frameSize = minOf(imageRect.width, imageRect.height) / clampedZoom
    val maxOffsetX = (imageRect.width - frameSize).coerceAtLeast(0f)
    val maxOffsetY = (imageRect.height - frameSize).coerceAtLeast(0f)
    val left = imageRect.left + ((cropHorizontalBias.coerceIn(-1f, 1f) + 1f) / 2f) * maxOffsetX
    val top = imageRect.top + ((cropVerticalBias.coerceIn(-1f, 1f) + 1f) / 2f) * maxOffsetY
    return Rect(
        left = left,
        top = top,
        right = left + frameSize,
        bottom = top + frameSize
    )
}

@Composable
private fun ImportGridPreview(
    cells: List<Int>,
    gridSize: Int
) {
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val canvasSize = maxWidth
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(canvasSize)
                .border(1.dp, Color(0xFFD8DDD7), RoundedCornerShape(18.dp))
                .background(Color.White, RoundedCornerShape(18.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (gridSize <= 0) return@Canvas
                val cellSize = size.width / gridSize
                cells.forEachIndexed { index, colorId ->
                    val row = index / gridSize
                    val column = index % gridSize
                    val topLeft = Offset(
                        x = column * cellSize,
                        y = row * cellSize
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

@Preview(showBackground = true)
@Composable
private fun ImportScreenPreview() {
    BeadStudioTheme {
        ImportScreen(
            uiState = ImportUiState(
                targetGridSize = 16,
                colorLimit = 3,
                previewCells = List(16 * 16) { index ->
                    when {
                        index % 3 == 0 -> 0
                        index % 5 == 0 -> 1
                        else -> 2
                    }
                },
                predictedUsage = mapOf(0 to 90, 1 to 80, 2 to 86)
            ),
            onBack = {},
            onPickImageClick = {},
            onProjectNameChange = {},
            onGridSizeChange = {},
            onColorLimitChange = {},
            onDitheringEnabledChange = {},
            onCropZoomChange = {},
            onCropHorizontalBiasChange = {},
            onCropVerticalBiasChange = {},
            onGenerateClick = {},
            snackbarHostState = SnackbarHostState()
        )
    }
}
