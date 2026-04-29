package com.yiyunchi.beadstudio.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class ProjectsMigrationAuditStatus {
    NO_DATA,
    PENDING_IMPORT,
    IMPORT_CONFIRMED,
    NEEDS_REVIEW
}

data class ProjectsMigrationAuditReport(
    val status: ProjectsMigrationAuditStatus,
    val legacyProjectMetadataCount: Int,
    val legacyCanvasFileCount: Int,
    val roomProjectCount: Int,
    val missingCanvasProjectIds: List<String>,
    val missingRoomProjectIds: List<String>,
    val checkedAtMillis: Long = System.currentTimeMillis()
) {
    val summaryLabel: String
        get() = when (status) {
            ProjectsMigrationAuditStatus.NO_DATA ->
                "迁移审计：没有旧文件数据，当前 Room 中有 $roomProjectCount 个项目"

            ProjectsMigrationAuditStatus.PENDING_IMPORT ->
                "迁移审计：检测到 $legacyProjectMetadataCount 个旧作品，Room 里还没有数据"

            ProjectsMigrationAuditStatus.IMPORT_CONFIRMED ->
                "迁移审计：旧文件 $legacyProjectMetadataCount 个，Room $roomProjectCount 个，迁移看起来正常"

            ProjectsMigrationAuditStatus.NEEDS_REVIEW ->
                "迁移审计：旧文件 $legacyProjectMetadataCount 个，Room $roomProjectCount 个，建议人工复核"
        }

    val detailLabel: String
        get() = buildString {
            append(
                "核对明细：旧元数据 $legacyProjectMetadataCount，旧画布文件 $legacyCanvasFileCount，Room 项目 $roomProjectCount"
            )
            if (missingCanvasProjectIds.isNotEmpty()) {
                append("，缺少画布 ${missingCanvasProjectIds.joinToString(limit = 3, truncated = " 等")}")
            }
            if (missingRoomProjectIds.isNotEmpty()) {
                append("，未迁入 Room ${missingRoomProjectIds.joinToString(limit = 3, truncated = " 等")}")
            }
        }

    val checkedAtLabel: String
        get() = "最近检查：${dateFormatter.format(Date(checkedAtMillis))}"

    private companion object {
        val dateFormatter = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault())
    }
}

object ProjectsMigrationAuditEvaluator {
    fun evaluate(
        legacyStorage: LegacyStorageSnapshot,
        roomProjectCount: Int,
        roomProjectIds: Set<String>
    ): ProjectsMigrationAuditReport {
        val missingCanvasProjectIds =
            (legacyStorage.projectIds - legacyStorage.canvasProjectIds).sorted()
        val missingRoomProjectIds =
            (legacyStorage.projectIds - roomProjectIds).sorted()
        val status = when {
            legacyStorage.projectMetadataCount == 0 -> ProjectsMigrationAuditStatus.NO_DATA
            roomProjectCount == 0 -> ProjectsMigrationAuditStatus.PENDING_IMPORT
            missingCanvasProjectIds.isEmpty() &&
                missingRoomProjectIds.isEmpty() &&
                legacyStorage.canvasFileCount >= legacyStorage.projectMetadataCount -> {
                ProjectsMigrationAuditStatus.IMPORT_CONFIRMED
            }

            else -> ProjectsMigrationAuditStatus.NEEDS_REVIEW
        }

        return ProjectsMigrationAuditReport(
            status = status,
            legacyProjectMetadataCount = legacyStorage.projectMetadataCount,
            legacyCanvasFileCount = legacyStorage.canvasFileCount,
            roomProjectCount = roomProjectCount,
            missingCanvasProjectIds = missingCanvasProjectIds,
            missingRoomProjectIds = missingRoomProjectIds
        )
    }
}
