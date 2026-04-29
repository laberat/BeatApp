package com.yiyunchi.beadstudio.data

import com.yiyunchi.beadstudio.data.model.EditorProject
import com.yiyunchi.beadstudio.data.model.ProjectSummary

interface ProjectsRepository {
    suspend fun listProjects(): List<ProjectSummary>
    suspend fun getProject(projectId: String): ProjectSummary?
    suspend fun createProject(
        name: String,
        gridSize: Int,
        initialCells: List<Int>? = null
    ): ProjectSummary
    suspend fun deleteProject(projectId: String)
    suspend fun loadEditorProject(projectId: String): EditorProject?
    suspend fun updateProjectCells(projectId: String, cells: List<Int>): ProjectSummary?
}
