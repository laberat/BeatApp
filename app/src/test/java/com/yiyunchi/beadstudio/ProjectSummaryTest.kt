package com.yiyunchi.beadstudio

import com.yiyunchi.beadstudio.data.model.ProjectStatus
import com.yiyunchi.beadstudio.data.model.ProjectSummary
import org.junit.Assert.assertEquals
import org.junit.Test

class ProjectSummaryTest {
    @Test
    fun draftProject_usesExpectedStatusLabel() {
        val project = ProjectSummary(
            id = "project-1",
            name = "测试作品",
            gridSize = 16,
            status = ProjectStatus.DRAFT,
            createdAt = 0L,
            updatedAt = 0L
        )

        assertEquals("待编辑", project.statusLabel)
        assertEquals("先继续上色，或导入图片后再微调。", project.statusDescription)
        assertEquals("继续编辑", project.primaryActionLabel)
    }
}
