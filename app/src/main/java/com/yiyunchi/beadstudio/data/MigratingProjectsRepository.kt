package com.yiyunchi.beadstudio.data

import com.yiyunchi.beadstudio.data.model.EditorProject
import com.yiyunchi.beadstudio.data.model.ProjectSummary
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class MigratingProjectsRepository(
    private val fileRepository: ProjectsMigrationSource,
    private val roomRepository: ProjectsMigrationTarget,
    private val migrationMonitor: ProjectsMigrationMonitor? = null
) : ProjectsRepository {

    private val migrationMutex = Mutex()

    @Volatile
    private var migrationChecked = false

    override suspend fun listProjects(): List<ProjectSummary> {
        ensureMigrated()
        refreshAudit()
        return roomRepository.listProjects()
    }

    override suspend fun getProject(projectId: String): ProjectSummary? {
        ensureMigrated()
        return roomRepository.getProject(projectId)
    }

    override suspend fun createProject(
        name: String,
        gridSize: Int,
        initialCells: List<Int>?
    ): ProjectSummary {
        ensureMigrated()
        return roomRepository.createProject(name, gridSize, initialCells).also {
            refreshAudit()
        }
    }

    override suspend fun deleteProject(projectId: String) {
        ensureMigrated()
        roomRepository.deleteProject(projectId)
        refreshAudit()
    }

    override suspend fun loadEditorProject(projectId: String): EditorProject? {
        ensureMigrated()
        return roomRepository.loadEditorProject(projectId)
    }

    override suspend fun updateProjectCells(
        projectId: String,
        cells: List<Int>
    ): ProjectSummary? {
        ensureMigrated()
        return roomRepository.updateProjectCells(projectId, cells)
    }

    private suspend fun ensureMigrated() {
        if (migrationChecked) return

        migrationMutex.withLock {
            if (migrationChecked) return

            if (roomRepository.isEmpty()) {
                val legacyProjects = fileRepository.loadAllEditorProjectsForMigration()
                if (legacyProjects.isEmpty()) {
                    migrationMonitor?.record(
                        ProjectsMigrationReport(
                            outcome = ProjectsMigrationOutcome.SKIPPED_NO_LEGACY_DATA,
                            legacyProjectCount = 0,
                            importedProjectCount = 0
                        )
                    )
                } else {
                    roomRepository.importProjects(legacyProjects)
                    migrationMonitor?.record(
                        ProjectsMigrationReport(
                            outcome = ProjectsMigrationOutcome.IMPORTED,
                            legacyProjectCount = legacyProjects.size,
                            importedProjectCount = legacyProjects.size
                        )
                    )
                }
            } else {
                migrationMonitor?.record(
                    ProjectsMigrationReport(
                        outcome = ProjectsMigrationOutcome.SKIPPED_TARGET_NOT_EMPTY,
                        legacyProjectCount = 0,
                        importedProjectCount = 0
                    )
                )
            }
            migrationChecked = true
            refreshAudit()
        }
    }

    private suspend fun refreshAudit() {
        val legacyStorage = fileRepository.inspectLegacyStorage()
        val roomProjectCount = roomRepository.countProjects()
        val roomProjectIds = roomRepository.inspectRoomProjectIds()
        migrationMonitor?.recordAudit(
            ProjectsMigrationAuditEvaluator.evaluate(
                legacyStorage = legacyStorage,
                roomProjectCount = roomProjectCount,
                roomProjectIds = roomProjectIds
            )
        )
    }
}
