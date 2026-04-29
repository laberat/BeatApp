package com.yiyunchi.beadstudio.data

import android.content.Context
import com.yiyunchi.beadstudio.data.model.EditorProject
import com.yiyunchi.beadstudio.data.model.EmptyCellColorId
import com.yiyunchi.beadstudio.data.model.ProjectStatus
import com.yiyunchi.beadstudio.data.model.ProjectSummary
import java.io.File
import java.util.UUID
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject

class FileProjectsRepository(
    context: Context,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO
) : ProjectsRepository, ProjectsMigrationSource {

    private val storageFile = File(context.filesDir, STORAGE_FILE_NAME)
    private val projectDirectory = File(context.filesDir, PROJECT_DIRECTORY_NAME)

    override suspend fun listProjects(): List<ProjectSummary> = withContext(ioDispatcher) {
        readProjects()
    }

    override suspend fun getProject(projectId: String): ProjectSummary? = withContext(ioDispatcher) {
        readProjects().firstOrNull { it.id == projectId }
    }

    suspend fun createProject(name: String, gridSize: Int): ProjectSummary =
        createProject(name = name, gridSize = gridSize, initialCells = null)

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
            val createdProject = ProjectSummary(
                id = UUID.randomUUID().toString(),
                name = normalizedName,
                gridSize = gridSize,
                status = status,
                createdAt = now,
                updatedAt = now
            )
            val updatedProjects = buildList {
                add(createdProject)
                addAll(readProjects())
            }
            writeProjects(updatedProjects)
            writeEditorProjectFile(
                projectId = createdProject.id,
                gridSize = createdProject.gridSize,
                cells = cells
            )
            createdProject
        }

    override suspend fun deleteProject(projectId: String): Unit = withContext(ioDispatcher) {
        val remainingProjects = readProjects().filterNot { it.id == projectId }
        writeProjects(remainingProjects)
        projectFile(projectId).delete()
    }

    override suspend fun loadEditorProject(projectId: String): EditorProject? = withContext(ioDispatcher) {
        val summary = readProjects().firstOrNull { it.id == projectId } ?: return@withContext null
        val cells = readProjectCells(summary)
        EditorProject(summary = summary, cells = cells)
    }

    override suspend fun loadAllEditorProjectsForMigration(): List<EditorProject> = withContext(ioDispatcher) {
        readProjects().map { summary ->
            EditorProject(
                summary = summary,
                cells = readProjectCells(summary)
            )
        }
    }

    override suspend fun inspectLegacyStorage(): LegacyStorageSnapshot = withContext(ioDispatcher) {
        val projects = readProjects()
        val canvasFiles = projectDirectory.listFiles { file ->
            file.isFile && file.extension == "json"
        }.orEmpty()
        LegacyStorageSnapshot(
            projectMetadataCount = projects.size,
            canvasFileCount = canvasFiles.size,
            projectIds = projects.mapTo(linkedSetOf()) { it.id },
            canvasProjectIds = canvasFiles.mapTo(linkedSetOf()) { it.nameWithoutExtension }
        )
    }

    override suspend fun updateProjectCells(
        projectId: String,
        cells: List<Int>
    ): ProjectSummary? = withContext(ioDispatcher) {
        val projects = readProjects()
        val target = projects.firstOrNull { it.id == projectId } ?: return@withContext null
        val nextStatus = if (cells.any { it != EmptyCellColorId }) {
            ProjectStatus.READY
        } else {
            ProjectStatus.DRAFT
        }
        val updatedProject = target.copy(
            status = nextStatus,
            updatedAt = System.currentTimeMillis()
        )
        val updatedProjects = projects.map { project ->
            if (project.id == projectId) updatedProject else project
        }.sortedByDescending { it.updatedAt }
        writeProjects(updatedProjects)
        writeEditorProjectFile(
            projectId = projectId,
            gridSize = updatedProject.gridSize,
            cells = cells
        )
        updatedProject
    }

    private fun readProjects(): List<ProjectSummary> {
        if (!storageFile.exists()) {
            return emptyList()
        }

        val rawText = storageFile.readText()
        if (rawText.isBlank()) {
            return emptyList()
        }

        return runCatching {
            val root = JSONArray(rawText)
            buildList {
                for (index in 0 until root.length()) {
                    add(root.getJSONObject(index).toProjectSummary())
                }
            }.sortedByDescending { it.updatedAt }
        }.getOrElse {
            emptyList()
        }
    }

    private fun writeProjects(projects: List<ProjectSummary>) {
        if (!storageFile.exists()) {
            storageFile.parentFile?.mkdirs()
            storageFile.createNewFile()
        }

        val payload = JSONArray()
        projects.forEach { project ->
            payload.put(project.toJson())
        }
        storageFile.writeText(payload.toString())
    }

    private fun readProjectCells(summary: ProjectSummary): List<Int> {
        val file = projectFile(summary.id)
        if (!file.exists()) {
            val cells = emptyCells(summary.gridSize)
            writeEditorProjectFile(summary.id, summary.gridSize, cells)
            return cells
        }

        return runCatching {
            val payload = JSONObject(file.readText())
            val storedGridSize = payload.optInt("gridSize", summary.gridSize)
            val cellsJson = payload.optJSONArray("cells") ?: JSONArray()
            val expectedSize = storedGridSize * storedGridSize
            MutableList(expectedSize) { index ->
                if (index < cellsJson.length()) {
                    cellsJson.optInt(index, EmptyCellColorId)
                } else {
                    EmptyCellColorId
                }
            }
        }.getOrElse {
            emptyCells(summary.gridSize)
        }
    }

    private fun writeEditorProjectFile(
        projectId: String,
        gridSize: Int,
        cells: List<Int>
    ) {
        if (!projectDirectory.exists()) {
            projectDirectory.mkdirs()
        }

        val payload = JSONObject()
            .put("gridSize", gridSize)
            .put("cells", JSONArray(cells))
        projectFile(projectId).writeText(payload.toString())
    }

    private fun projectFile(projectId: String): File {
        return File(projectDirectory, "$projectId.json")
    }

    private fun emptyCells(gridSize: Int): List<Int> {
        return List(gridSize * gridSize) { EmptyCellColorId }
    }

    private fun ProjectSummary.toJson(): JSONObject {
        return JSONObject()
            .put("id", id)
            .put("name", name)
            .put("gridSize", gridSize)
            .put("status", status.name)
            .put("createdAt", createdAt)
            .put("updatedAt", updatedAt)
    }

    private fun JSONObject.toProjectSummary(): ProjectSummary {
        return ProjectSummary(
            id = getString("id"),
            name = getString("name"),
            gridSize = getInt("gridSize"),
            status = ProjectStatus.valueOf(optString("status", ProjectStatus.DRAFT.name)),
            createdAt = getLong("createdAt"),
            updatedAt = getLong("updatedAt")
        )
    }

    private companion object {
        const val STORAGE_FILE_NAME = "projects.json"
        const val PROJECT_DIRECTORY_NAME = "projects"
    }
}
