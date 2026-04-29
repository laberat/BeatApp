package com.yiyunchi.beadstudio.data.model

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ProjectStatus {
    DRAFT,
    READY
}

data class ProjectSummary(
    val id: String,
    val name: String,
    val gridSize: Int,
    val status: ProjectStatus,
    val createdAt: Long,
    val updatedAt: Long
) {
    val statusLabel: String
        get() = when (status) {
            ProjectStatus.DRAFT -> "待编辑"
            ProjectStatus.READY -> "可制作"
        }

    val statusDescription: String
        get() = when (status) {
            ProjectStatus.DRAFT -> "先继续上色，或导入图片后再微调。"
            ProjectStatus.READY -> "已经可以按统计准备材料，也可以继续微调。"
        }

    val primaryActionLabel: String
        get() = when (status) {
            ProjectStatus.DRAFT -> "继续编辑"
            ProjectStatus.READY -> "打开作品"
        }

    val updatedAtLabel: String
        get() = dateFormatter.format(Date(updatedAt))

    companion object {
        private val dateFormatter = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault())
    }
}
