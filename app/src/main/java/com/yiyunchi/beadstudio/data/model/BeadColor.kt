package com.yiyunchi.beadstudio.data.model

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb

data class BeadColor(
    val id: Int,
    val name: String,
    val color: Color
)

data class PaletteRgb(
    val id: Int,
    val name: String,
    val argb: Int
)

val defaultBeadPalette = listOf(
    BeadColor(id = 0, name = "莓果红", color = Color(0xFFD95B6A)),
    BeadColor(id = 1, name = "杏子黄", color = Color(0xFFF2C14E)),
    BeadColor(id = 2, name = "豆叶绿", color = Color(0xFF6FB07F)),
    BeadColor(id = 3, name = "湖水蓝", color = Color(0xFF5FA8D3)),
    BeadColor(id = 4, name = "夜幕蓝", color = Color(0xFF2D4059))
)

val defaultPaletteRgb = defaultBeadPalette.map { beadColor ->
    PaletteRgb(
        id = beadColor.id,
        name = beadColor.name,
        argb = beadColor.color.toArgb()
    )
}

const val EmptyCellColorId = -1
