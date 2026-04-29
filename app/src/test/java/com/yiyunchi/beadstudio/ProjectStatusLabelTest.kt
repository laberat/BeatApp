package com.yiyunchi.beadstudio

import com.yiyunchi.beadstudio.data.model.ProjectStatus
import com.yiyunchi.beadstudio.data.model.ProjectSummary
import org.junit.Assert.assertEquals
import org.junit.Test

class ProjectStatusLabelTest {
    @Test
    fun readyProject_usesExpectedStatusLabel() {
        val project = ProjectSummary(
            id = "project-2",
            name = "已完成作品",
            gridSize = 32,
            status = ProjectStatus.READY,
            createdAt = 0L,
            updatedAt = 0L
        )

        assertEquals("可制作", project.statusLabel)
        assertEquals("已经可以按统计准备材料，也可以继续微调。", project.statusDescription)
        assertEquals("打开作品", project.primaryActionLabel)
    }
}
