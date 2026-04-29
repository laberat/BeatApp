package com.yiyunchi.beadstudio

import com.yiyunchi.beadstudio.data.LegacyStorageSnapshot
import com.yiyunchi.beadstudio.data.ProjectsMigrationAuditEvaluator
import com.yiyunchi.beadstudio.data.ProjectsMigrationAuditStatus
import org.junit.Assert.assertEquals
import org.junit.Test

class ProjectsMigrationAuditEvaluatorTest {
    @Test
    fun noLegacyData_isReportedAsNoData() {
        val report = ProjectsMigrationAuditEvaluator.evaluate(
            legacyStorage = LegacyStorageSnapshot(
                projectMetadataCount = 0,
                canvasFileCount = 0,
                projectIds = emptySet(),
                canvasProjectIds = emptySet()
            ),
            roomProjectCount = 3,
            roomProjectIds = setOf("room-1", "room-2", "room-3")
        )

        assertEquals(ProjectsMigrationAuditStatus.NO_DATA, report.status)
    }

    @Test
    fun legacyWithoutRoom_isReportedAsPendingImport() {
        val report = ProjectsMigrationAuditEvaluator.evaluate(
            legacyStorage = LegacyStorageSnapshot(
                projectMetadataCount = 2,
                canvasFileCount = 2,
                projectIds = setOf("legacy-1", "legacy-2"),
                canvasProjectIds = setOf("legacy-1", "legacy-2")
            ),
            roomProjectCount = 0,
            roomProjectIds = emptySet()
        )

        assertEquals(ProjectsMigrationAuditStatus.PENDING_IMPORT, report.status)
    }

    @Test
    fun roomCoveringLegacy_isReportedAsImportConfirmed() {
        val report = ProjectsMigrationAuditEvaluator.evaluate(
            legacyStorage = LegacyStorageSnapshot(
                projectMetadataCount = 2,
                canvasFileCount = 2,
                projectIds = setOf("legacy-1", "legacy-2"),
                canvasProjectIds = setOf("legacy-1", "legacy-2")
            ),
            roomProjectCount = 4,
            roomProjectIds = setOf("legacy-1", "legacy-2", "room-3", "room-4")
        )

        assertEquals(ProjectsMigrationAuditStatus.IMPORT_CONFIRMED, report.status)
    }

    @Test
    fun missingLegacyCanvasOrFewerRoomProjects_needsReview() {
        val report = ProjectsMigrationAuditEvaluator.evaluate(
            legacyStorage = LegacyStorageSnapshot(
                projectMetadataCount = 3,
                canvasFileCount = 2,
                projectIds = setOf("legacy-1", "legacy-2", "legacy-3"),
                canvasProjectIds = setOf("legacy-1", "legacy-2")
            ),
            roomProjectCount = 2,
            roomProjectIds = setOf("legacy-1", "legacy-2")
        )

        assertEquals(ProjectsMigrationAuditStatus.NEEDS_REVIEW, report.status)
        assertEquals(listOf("legacy-3"), report.missingCanvasProjectIds)
        assertEquals(listOf("legacy-3"), report.missingRoomProjectIds)
    }

    @Test
    fun matchingCountsButMissingIds_stillNeedsReview() {
        val report = ProjectsMigrationAuditEvaluator.evaluate(
            legacyStorage = LegacyStorageSnapshot(
                projectMetadataCount = 2,
                canvasFileCount = 2,
                projectIds = setOf("legacy-1", "legacy-2"),
                canvasProjectIds = setOf("legacy-1", "legacy-2")
            ),
            roomProjectCount = 2,
            roomProjectIds = setOf("legacy-1", "room-only")
        )

        assertEquals(ProjectsMigrationAuditStatus.NEEDS_REVIEW, report.status)
        assertEquals(emptyList<String>(), report.missingCanvasProjectIds)
        assertEquals(listOf("legacy-2"), report.missingRoomProjectIds)
    }
}
