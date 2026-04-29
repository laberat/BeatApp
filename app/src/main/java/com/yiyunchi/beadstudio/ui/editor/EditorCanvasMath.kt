package com.yiyunchi.beadstudio.ui.editor

fun cellIndexAtPosition(
    x: Float,
    y: Float,
    canvasSizePx: Float,
    gridSize: Int
): Int? {
    if (canvasSizePx <= 0f || gridSize <= 0) return null
    if (x < 0f || y < 0f || x >= canvasSizePx || y >= canvasSizePx) return null

    val cellSizePx = canvasSizePx / gridSize
    val column = (x / cellSizePx).toInt()
    val row = (y / cellSizePx).toInt()
    if (row !in 0 until gridSize || column !in 0 until gridSize) return null

    return row * gridSize + column
}

fun clampCanvasPan(
    pan: Float,
    canvasSizePx: Float,
    zoom: Float
): Float {
    if (canvasSizePx <= 0f || zoom <= 1f) return 0f

    val scaledCanvasSize = canvasSizePx * zoom
    val minPan = canvasSizePx - scaledCanvasSize
    return pan.coerceIn(minPan, 0f)
}

fun cellIndexAtViewportPosition(
    x: Float,
    y: Float,
    canvasSizePx: Float,
    gridSize: Int,
    zoom: Float,
    panX: Float,
    panY: Float
): Int? {
    if (zoom <= 0f) return null

    val logicalX = (x - panX) / zoom
    val logicalY = (y - panY) / zoom
    return cellIndexAtPosition(
        x = logicalX,
        y = logicalY,
        canvasSizePx = canvasSizePx,
        gridSize = gridSize
    )
}
