package com.yiyunchi.beadstudio.data

import com.yiyunchi.beadstudio.data.model.EditorProject

interface ProjectsMigrationSource {
    suspend fun loadAllEditorProjectsForMigration(): List<EditorProject>
    suspend fun inspectLegacyStorage(): LegacyStorageSnapshot
}

interface ProjectsMigrationTarget : ProjectsRepository {
    suspend fun isEmpty(): Boolean
    suspend fun importProjects(projects: List<EditorProject>)
    suspend fun countProjects(): Int
    suspend fun inspectRoomProjectIds(): Set<String>
}

data class LegacyStorageSnapshot(
    val projectMetadataCount: Int,
    val canvasFileCount: Int,
    val projectIds: Set<String> = emptySet(),
    val canvasProjectIds: Set<String> = emptySet()
)
