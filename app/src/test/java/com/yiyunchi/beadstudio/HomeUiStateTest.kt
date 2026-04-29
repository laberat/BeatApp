package com.yiyunchi.beadstudio

import com.yiyunchi.beadstudio.data.model.ProjectStatus
import com.yiyunchi.beadstudio.data.model.ProjectSummary
import com.yiyunchi.beadstudio.ui.home.HomeUiState
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeUiStateTest {
    @Test
    fun projectSummaryLabel_prefersReadyCountWhenAvailable() {
        val uiState = HomeUiState(
            projects = listOf(
                ProjectSummary("1", "A", 16, ProjectStatus.DRAFT, 0L, 0L),
                ProjectSummary("2", "B", 16, ProjectStatus.READY, 0L, 0L)
            ),
            isLoading = false
        )

        assertEquals("1 个可制作", uiState.projectSummaryLabel)
        assertEquals("继续补齐草稿并导出 PNG", uiState.nextActionHint)
    }

    @Test
    fun emptyState_usesFirstStepHint() {
        val uiState = HomeUiState(
            projects = emptyList(),
            isLoading = false
        )

        assertEquals("还没有草稿", uiState.projectSummaryLabel)
        assertEquals("先新建或导入一张作品", uiState.nextActionHint)
    }

    @Test
    fun engineeringStatus_defaultsAreReadable() {
        val uiState = HomeUiState()

        assertEquals("存储：等待第一次检查", uiState.storageStatusLabel)
        assertEquals("核对明细：等待第一次检查", uiState.storageDetailLabel)
        assertEquals("最近检查：等待第一次检查", uiState.storageCheckedAtLabel)
        assertEquals("制作说明：等待装配", uiState.agentStatusLabel)
        assertEquals("Harness：等待默认样例自检", uiState.harnessStatusLabel)
        assertEquals("网关：等待装配", uiState.gatewayStatusLabel)
        assertEquals("回退：等待装配", uiState.fallbackStatusLabel)
        assertEquals("配置：等待装配", uiState.gatewayConfigStatusLabel)
    }
}
