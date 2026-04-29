package com.yiyunchi.beadstudio.data

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ProjectsMigrationOutcome {
    IMPORTED,
    SKIPPED_TARGET_NOT_EMPTY,
    SKIPPED_NO_LEGACY_DATA
}

data class ProjectsMigrationReport(
    val outcome: ProjectsMigrationOutcome,
    val legacyProjectCount: Int,
    val importedProjectCount: Int,
    val checkedAtMillis: Long = System.currentTimeMillis()
) {
    val userVisibleSummary: String?
        get() = when (outcome) {
            ProjectsMigrationOutcome.IMPORTED ->
                "已迁移旧数据：$importedProjectCount 个作品已转入新存储"

            ProjectsMigrationOutcome.SKIPPED_TARGET_NOT_EMPTY,
            ProjectsMigrationOutcome.SKIPPED_NO_LEGACY_DATA -> null
        }
}

class ProjectsMigrationMonitor {
    private val _latestReport = MutableStateFlow<ProjectsMigrationReport?>(null)
    val latestReport: StateFlow<ProjectsMigrationReport?> = _latestReport.asStateFlow()
    private val _latestAudit = MutableStateFlow<ProjectsMigrationAuditReport?>(null)
    val latestAudit: StateFlow<ProjectsMigrationAuditReport?> = _latestAudit.asStateFlow()

    @Volatile
    private var userSummaryConsumed = false

    fun record(report: ProjectsMigrationReport) {
        _latestReport.value = report
        userSummaryConsumed = false
    }

    fun recordAudit(audit: ProjectsMigrationAuditReport) {
        _latestAudit.value = audit
    }

    fun consumeUserVisibleSummary(): String? {
        if (userSummaryConsumed) return null
        val summary = _latestReport.value?.userVisibleSummary ?: return null
        userSummaryConsumed = true
        return summary
    }
}
