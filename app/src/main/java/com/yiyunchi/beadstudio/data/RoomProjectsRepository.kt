package com.yiyunchi.beadstudio.data

import androidx.room.withTransaction
import com.yiyunchi.beadstudio.data.local.BeadStudioDatabase
import com.yiyunchi.beadstudio.data.local.ProjectCanvasEntity
import com.yiyunchi.beadstudio.data.local.toCellsJson
import com.yiyunchi.beadstudio.data.local.toEditorProject
import com.yiyunchi.beadstudio.data.local.toEntity
import com.yiyunchi.beadstudio.data.local.toProjectSummary
import com.yiyunchi.beadstudio.data.model.EditorProject
import com.yiyunchi.beadstudio.data.model.EmptyCellColorId
import com.yiyunchi.beadstudio.data.model.ProjectStatus
import com.yiyunchi.beadstudio.data.model.ProjectSummary
import java.util.UUID
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class RoomProjectsRepository(
    private val database: BeadStudioDatabase,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ProjectsRepository, ProjectsMigrationTarget {

    private val projectDao = database.projectDao()

    override suspend fun listProjects(): List<ProjectSummary> = withContext(ioDispatcher) {
        projectDao.listProjects().map { it.toProjectSummary() }
    }

    override suspend fun getProject(projectId: String): ProjectSummary? = withContext(ioDispatcher) {
        projectDao.getProject(projectId)?.toProjectSummary()
    }

    override suspend fun createProject(
        name: String,
        gridSize: Int,
        initialCells: List<Int>?
    ): ProjectSummary = withContext(ioDispatcher) {
        val normalizedName = name.trim().ifEmpty { "未命名作品" }
        val now = System.currentTimeMillis()
        val cells = initialCells?.takeIf { it.size == gridSize * gridSize } ?: emptyCells(gridSize)
        val status = if (cells.any { it != EmptyCellColorId }) {
            ProjectStatus.READY
        } else {
            ProjectStatus.DRAFT
        }
        val project = ProjectSummary(
            id = UUID.randomUUID().toString(),
            name = normalizedName,
            gridSize = gridSize,
            status = status,
            createdAt = now,
            updatedAt = now
        )
        database.withTransaction {
            projectDao.upsertProject(project.toEntity())
            projectDao.upsertCanvas(
                ProjectCanvasEntity(
                    projectId = project.id,
                    cellsJson = cells.toCellsJson()
                )
            )
        }
        project
    }

    override suspend fun deleteProject(projectId: String): Unit = withContext(ioDispatcher) {
        projectDao.deleteProject(projectId)
    }

    override suspend fun loadEditorProject(projectId: String): EditorProject? = withContext(ioDispatcher) {
        projectDao.getProjectWithCanvas(projectId)?.toEditorProject()
    }

    override suspend fun updateProjectCells(
        projectId: String,
        cells: List<Int>
    ): ProjectSummary? = withContext(ioDispatcher) {
        val currentProject = projectDao.getProject(projectId)?.toProjectSummary() ?: return@withContext null
        val updatedProject = currentProject.copy(
            status = if (cells.any { it != EmptyCellColorId }) {
                ProjectStatus.READY
            } else {
                ProjectStatus.DRAFT
            },
            updatedAt = System.currentTimeMillis()
        )
        database.withTransaction {
            projectDao.upsertProject(updatedProject.toEntity())
            projectDao.upsertCanvas(
                ProjectCanvasEntity(
                    projectId = projectId,
                    cellsJson = cells.toCellsJson()
                )
            )
        }
        updatedProject
    }

    override suspend fun isEmpty(): Boolean = withContext(ioDispatcher) {
        projectDao.countProjects() == 0
    }

    override suspend fun countProjects(): Int = withContext(ioDispatcher) {
        projectDao.countProjects()
    }

    override suspend fun inspectRoomProjectIds(): Set<String> = withContext(ioDispatcher) {
        projectDao.listProjects().mapTo(linkedSetOf()) { it.id }
    }

    override suspend fun importProjects(projects: List<EditorProject>) = withContext(ioDispatcher) {
        if (projects.isEmpty()) return@withContext

        database.withTransaction {
            projects.forEach { editorProject ->
                projectDao.upsertProject(editorProject.summary.toEntity())
                projectDao.upsertCanvas(
                    ProjectCanvasEntity(
                        projectId = editorProject.summary.id,
                        cellsJson = editorProject.cells.toCellsJson()
                    )
                )
            }
        }
    }

    private fun emptyCells(gridSize: Int): List<Int> {
        return List(gridSize * gridSize) { EmptyCellColorId }
    }
}
