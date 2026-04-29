package com.yiyunchi.beadstudio.ui.home

object HomeProjectPresets {
    fun defaultProjectName(gridSize: Int): String {
        return "未命名作品 ${gridSize}x$gridSize"
    }

    fun gridSizeHint(gridSize: Int): String {
        return when (gridSize) {
            16 -> "适合第一次尝试，完成速度最快。"
            32 -> "适合做头像、杯垫和大多数小图案。"
            48 -> "适合细节更多的图片模板。"
            else -> "按这个尺寸创建新的拼豆草稿。"
        }
    }
}
