package com.yiyunchi.beadstudio

import com.yiyunchi.beadstudio.agent.guide.ProjectGuideHarnessHealth
import com.yiyunchi.beadstudio.data.ProjectsMigrationAuditReport
import com.yiyunchi.beadstudio.data.ProjectsMigrationAuditStatus
import com.yiyunchi.beadstudio.data.ProjectsMigrationOutcome
import com.yiyunchi.beadstudio.data.ProjectsMigrationReport
import com.yiyunchi.beadstudio.ui.home.HomeStatusFormatter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HomeStatusFormatterTest {
    @Test
    fun storageStatusLabels_preferAuditWhenAvailable() {
        val labels = HomeStatusFormatter.storageStatusLabels(
            audit = ProjectsMigrationAuditReport(
                status = ProjectsMigrationAuditStatus.IMPORT_CONFIRMED,
                legacyProjectMetadataCount = 2,
                legacyCanvasFileCount = 2,
                roomProjectCount = 2,
                missingCanvasProjectIds = emptyList(),
                missingRoomProjectIds = emptyList(),
                checkedAtMillis = 0L
            ),
            report = ProjectsMigrationReport(
                outcome = ProjectsMigrationOutcome.IMPORTED,
                legacyProjectCount = 2,
                importedProjectCount = 2,
                checkedAtMillis = 0L
            )
        )

        assertEquals("迁移审计：旧文件 2 个，Room 2 个，迁移看起来正常", labels.summaryLabel)
        assertEquals("核对明细：旧元数据 2，旧画布文件 2，Room 项目 2", labels.detailLabel)
        assertTrue(labels.checkedAtLabel.startsWith("最近检查："))
    }

    @Test
    fun storageStatusLabels_includeMissingIdsWhenAuditNeedsReview() {
        val labels = HomeStatusFormatter.storageStatusLabels(
            audit = ProjectsMigrationAuditReport(
                status = ProjectsMigrationAuditStatus.NEEDS_REVIEW,
                legacyProjectMetadataCount = 3,
                legacyCanvasFileCount = 2,
                roomProjectCount = 2,
                missingCanvasProjectIds = listOf("legacy-3"),
                missingRoomProjectIds = listOf("legacy-2", "legacy-3"),
                checkedAtMillis = 0L
            ),
            report = null
        )

        assertEquals("迁移审计：旧文件 3 个，Room 2 个，建议人工复核", labels.summaryLabel)
        assertEquals(
            "核对明细：旧元数据 3，旧画布文件 2，Room 项目 2，缺少画布 legacy-3，未迁入 Room legacy-2, legacy-3",
            labels.detailLabel
        )
    }

    @Test
    fun storageStatusLabels_fallBackToReportWhenAuditMissing() {
        val labels = HomeStatusFormatter.storageStatusLabels(
            audit = null,
            report = ProjectsMigrationReport(
                outcome = ProjectsMigrationOutcome.SKIPPED_NO_LEGACY_DATA,
                legacyProjectCount = 0,
                importedProjectCount = 0,
                checkedAtMillis = 0L
            )
        )

        assertEquals("存储：没有旧文件数据，当前直接使用 Room", labels.summaryLabel)
        assertEquals("核对明细：等待第一次检查", labels.detailLabel)
        assertEquals("最近检查：等待第一次检查", labels.checkedAtLabel)
    }

    @Test
    fun harnessStatusLabel_reportsDegradedModeWhenHealthMissing() {
        assertEquals(
            "Harness：默认样例自检失败，当前跳过基线统计",
            HomeStatusFormatter.harnessStatusLabel(health = null)
        )
    }

    @Test
    fun harnessStatusLabel_usesEvaluatorSummaryWhenAvailable() {
        assertEquals(
            "Harness：2/3 个默认样例通过",
            HomeStatusFormatter.harnessStatusLabel(
                ProjectGuideHarnessHealth(
                    passingCases = 2,
                    totalCases = 3
                )
            )
        )
    }

    @Test
    fun projectsLoadFailureMessage_mentionsCachedProjectsWhenPresent() {
        assertEquals(
            "首页刷新失败：已保留当前作品列表",
            HomeStatusFormatter.projectsLoadFailureMessage(hasCachedProjects = true)
        )
        assertEquals(
            "首页加载失败：暂时无法读取作品列表",
            HomeStatusFormatter.projectsLoadFailureMessage(hasCachedProjects = false)
        )
    }

    @Test
    fun deleteProjectFailureMessage_includesProjectNameWhenKnown() {
        assertEquals(
            "删除作品失败：测试胸针 仍保留在列表中",
            HomeStatusFormatter.deleteProjectFailureMessage("测试胸针")
        )
        assertEquals(
            "删除作品失败：请稍后再试",
            HomeStatusFormatter.deleteProjectFailureMessage(null)
        )
    }
}
