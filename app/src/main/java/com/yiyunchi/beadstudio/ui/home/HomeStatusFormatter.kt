package com.yiyunchi.beadstudio.ui.home

import com.yiyunchi.beadstudio.agent.guide.ProjectGuideHarnessHealth
import com.yiyunchi.beadstudio.data.ProjectsMigrationAuditReport
import com.yiyunchi.beadstudio.data.ProjectsMigrationOutcome
import com.yiyunchi.beadstudio.data.ProjectsMigrationReport

data class HomeStorageStatusLabels(
    val summaryLabel: String,
    val detailLabel: String,
    val checkedAtLabel: String
)

object HomeStatusFormatter {
    fun storageStatusLabels(
        audit: ProjectsMigrationAuditReport?,
        report: ProjectsMigrationReport?
    ): HomeStorageStatusLabels {
        return if (audit != null) {
            HomeStorageStatusLabels(
                summaryLabel = audit.summaryLabel,
                detailLabel = audit.detailLabel,
                checkedAtLabel = audit.checkedAtLabel
            )
        } else {
            HomeStorageStatusLabels(
                summaryLabel = report.toStorageStatusLabel(),
                detailLabel = "核对明细：等待第一次检查",
                checkedAtLabel = "最近检查：等待第一次检查"
            )
        }
    }

    fun harnessStatusLabel(health: ProjectGuideHarnessHealth?): String {
        return health?.summaryLabel ?: "Harness：默认样例自检失败，当前跳过基线统计"
    }

    fun projectsLoadFailureMessage(hasCachedProjects: Boolean): String {
        return if (hasCachedProjects) {
            "首页刷新失败：已保留当前作品列表"
        } else {
            "首页加载失败：暂时无法读取作品列表"
        }
    }

    fun createProjectFailureMessage(): String = "创建作品失败：请稍后再试"

    fun deleteProjectFailureMessage(projectName: String?): String {
        return if (projectName.isNullOrBlank()) {
            "删除作品失败：请稍后再试"
        } else {
            "删除作品失败：$projectName 仍保留在列表中"
        }
    }

    private fun ProjectsMigrationReport?.toStorageStatusLabel(): String {
        return when (this?.outcome) {
            ProjectsMigrationOutcome.IMPORTED -> "存储：已迁移 $importedProjectCount 个旧作品，当前默认走 Room"
            ProjectsMigrationOutcome.SKIPPED_TARGET_NOT_EMPTY -> "存储：Room 已接管，本次无需导入旧数据"
            ProjectsMigrationOutcome.SKIPPED_NO_LEGACY_DATA -> "存储：没有旧文件数据，当前直接使用 Room"
            null -> "存储：等待第一次检查"
        }
    }
}
