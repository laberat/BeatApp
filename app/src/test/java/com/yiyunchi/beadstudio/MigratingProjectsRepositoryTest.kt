package com.yiyunchi.beadstudio

import com.yiyunchi.beadstudio.data.MigratingProjectsRepository
import com.yiyunchi.beadstudio.data.LegacyStorageSnapshot
import com.yiyunchi.beadstudio.data.ProjectsMigrationAuditStatus
import com.yiyunchi.beadstudio.data.ProjectsMigrationMonitor
import com.yiyunchi.beadstudio.data.ProjectsMigrationOutcome
import com.yiyunchi.beadstudio.data.ProjectsMigrationSource
import com.yiyunchi.beadstudio.data.ProjectsMigrationTarget
import com.yiyunchi.beadstudio.data.model.EditorProject
import com.yiyunchi.beadstudio.data.model.EmptyCellColorId
import com.yiyunchi.beadstudio.data.model.ProjectStatus
import com.yiyunchi.beadstudio.data.model.ProjectSummary
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class MigratingProjectsRepositoryTest {
    @Test
    fun listProjects_importsLegacyDataOnceWhenRoomIsEmpty() = runBlocking {
        val legacyProject = sampleEditorProject(id = "legacy-1", updatedAt = 10L)
        val source = FakeMigrationSource(projects = listOf(legacyProject))
        val target = FakeMigrationTarget(isInitiallyEmpty = true)
        val monitor = ProjectsMigrationMonitor()
        val repository = MigratingProjectsRepository(source, target, monitor)

        val firstResult = repository.listProjects()
        val secondResult = repository.listProjects()

        assertEquals(1, source.loadCalls)
        assertEquals(1, target.importCalls)
        assertEquals(listOf(legacyProject.summary), firstResult)
        assertEquals(firstResult, secondResult)
        assertEquals(ProjectsMigrationOutcome.IMPORTED, monitor.latestReport.value?.outcome)
        assertEquals(ProjectsMigrationAuditStatus.IMPORT_CONFIRMED, monitor.latestAudit.value?.status)
        assertEquals("已迁移旧数据：1 个作品已转入新存储", monitor.consumeUserVisibleSummary())
        assertEquals(null, monitor.consumeUserVisibleSummary())
    }

    @Test
    fun listProjects_skipsImportButFlagsAuditWhenRoomContainsDifferentIds() = runBlocking {
        val existingProject = sampleEditorProject(id = "room-1", updatedAt = 20L)
        val source = FakeMigrationSource(projects = listOf(sampleEditorProject(id = "legacy-2", updatedAt = 5L)))
        val target = FakeMigrationTarget(
            isInitiallyEmpty = false,
            seedProjects = listOf(existingProject)
        )
        val monitor = ProjectsMigrationMonitor()
        val repository = MigratingProjectsRepository(source, target, monitor)

        val projects = repository.listProjects()

        assertEquals(0, source.loadCalls)
        assertEquals(0, target.importCalls)
        assertEquals(listOf(existingProject.summary), projects)
        assertEquals(ProjectsMigrationOutcome.SKIPPED_TARGET_NOT_EMPTY, monitor.latestReport.value?.outcome)
        assertEquals(ProjectsMigrationAuditStatus.NEEDS_REVIEW, monitor.latestAudit.value?.status)
        assertEquals(listOf("legacy-2"), monitor.latestAudit.value?.missingRoomProjectIds)
        assertEquals(null, monitor.consumeUserVisibleSummary())
    }

    @Test
    fun createAndLoadAfterMigration_usesRoomTargetOnly() = runBlocking {
        val legacyProject = sampleEditorProject(id = "legacy-3", updatedAt = 30L)
        val source = FakeMigrationSource(projects = listOf(legacyProject))
        val target = FakeMigrationTarget(isInitiallyEmpty = true)
        val repository = MigratingProjectsRepository(source, target)

        repository.listProjects()
        val createdProject = repository.createProject(
            name = "新项目",
            gridSize = 16,
            initialCells = listOf(1, 2, 3, 4)
        )
        val loadedProject = repository.loadEditorProject(createdProject.id)

        assertEquals(1, source.loadCalls)
        assertEquals(1, target.importCalls)
        assertEquals(1, target.createCalls)
        assertEquals(createdProject.id, loadedProject?.summary?.id)
        assertEquals(listOf(1, 2, 3, 4), loadedProject?.cells)
    }

    @Test
    fun concurrentFirstAccess_importsOnlyOnce() = runBlocking {
        val legacyProject = sampleEditorProject(id = "legacy-4", updatedAt = 40L)
        val source = FakeMigrationSource(projects = listOf(legacyProject))
        val target = FakeMigrationTarget(isInitiallyEmpty = true)
        val repository = MigratingProjectsRepository(source, target)

        val results = List(4) {
            async { repository.listProjects() }
        }.awaitAll()

        assertEquals(1, source.loadCalls)
        assertEquals(1, target.importCalls)
        assertEquals(
            List(4) { listOf(legacyProject.summary) },
            results
        )
    }

    @Test
    fun listProjects_recordsNoLegacyDataWhenNothingNeedsImport() = runBlocking {
        val source = FakeMigrationSource(projects = emptyList())
        val target = FakeMigrationTarget(isInitiallyEmpty = true)
        val monitor = ProjectsMigrationMonitor()
        val repository = MigratingProjectsRepository(source, target, monitor)

        val projects = repository.listProjects()

        assertEquals(emptyList<ProjectSummary>(), projects)
        assertEquals(1, source.loadCalls)
        assertEquals(0, target.importCalls)
        assertEquals(ProjectsMigrationOutcome.SKIPPED_NO_LEGACY_DATA, monitor.latestReport.value?.outcome)
        assertEquals(ProjectsMigrationAuditStatus.NO_DATA, monitor.latestAudit.value?.status)
        assertEquals(null, monitor.consumeUserVisibleSummary())
    }

    private fun sampleEditorProject(
        id: String,
        updatedAt: Long
    ): EditorProject {
        return EditorProject(
            summary = ProjectSummary(
                id = id,
                name = "作品-$id",
                gridSize = 2,
                status = ProjectStatus.READY,
                createdAt = updatedAt - 1,
                updatedAt = updatedAt
            ),
            cells = listOf(1, 2, 3, 4)
        )
    }
}

private class FakeMigrationSource(
    private val projects: List<EditorProject>,
    private val canvasProjectIds: Set<String> = projects.mapTo(linkedSetOf()) { it.summary.id }
) : ProjectsMigrationSource {
    var loadCalls: Int = 0

    override suspend fun loadAllEditorProjectsForMigration(): List<EditorProject> {
        loadCalls += 1
        return projects
    }

    override suspend fun inspectLegacyStorage(): LegacyStorageSnapshot {
        return LegacyStorageSnapshot(
            projectMetadataCount = projects.size,
            canvasFileCount = canvasProjectIds.size,
            projectIds = projects.mapTo(linkedSetOf()) { it.summary.id },
            canvasProjectIds = canvasProjectIds
        )
    }
}

private class FakeMigrationTarget(
    isInitiallyEmpty: Boolean,
    seedProjects: List<EditorProject> = emptyList()
) : ProjectsMigrationTarget {
    private val projects = linkedMapOf<String, EditorProject>()
    private var empty = isInitiallyEmpty

    var importCalls: Int = 0
    var createCalls: Int = 0

    init {
        seedProjects.forEach { project ->
            projects[project.summary.id] = project
        }
    }

    override suspend fun isEmpty(): Boolean = empty && projects.isEmpty()

    override suspend fun countProjects(): Int = projects.size

    override suspend fun inspectRoomProjectIds(): Set<String> {
        return projects.keys.toSet()
    }

    override suspend fun importProjects(projects: List<EditorProject>) {
        importCalls += 1
        projects.forEach { project ->
            this.projects[project.summary.id] = project
        }
        empty = false
    }

    override suspend fun listProjects(): List<ProjectSummary> {
        return projects.values
            .map { it.summary }
            .sortedByDescending { it.updatedAt }
    }

    override suspend fun getProject(projectId: String): ProjectSummary? {
        return projects[projectId]?.summary
    }

    override suspend fun createProject(
        name: String,
        gridSize: Int,
        initialCells: List<Int>?
    ): ProjectSummary {
        createCalls += 1
        val id = "created-$createCalls"
        val now = 1000L + createCalls
        val project = EditorProject(
            summary = ProjectSummary(
                id = id,
                name = name,
                gridSize = gridSize,
                status = if (initialCells.orEmpty().any { it != EmptyCellColorId }) ProjectStatus.READY else ProjectStatus.DRAFT,
                createdAt = now,
                updatedAt = now
            ),
            cells = initialCells.orEmpty()
        )
        projects[id] = project
        empty = false
        return project.summary
    }

    override suspend fun deleteProject(projectId: String) {
        projects.remove(projectId)
    }

    override suspend fun loadEditorProject(projectId: String): EditorProject? {
        return projects[projectId]
    }

    override suspend fun updateProjectCells(
        projectId: String,
        cells: List<Int>
    ): ProjectSummary? {
        val existing = projects[projectId] ?: return null
        val updated = existing.copy(
            summary = existing.summary.copy(
                status = if (cells.any { it != EmptyCellColorId }) ProjectStatus.READY else ProjectStatus.DRAFT,
                updatedAt = existing.summary.updatedAt + 1
            ),
            cells = cells
        )
        projects[projectId] = updated
        return updated.summary
    }
}
