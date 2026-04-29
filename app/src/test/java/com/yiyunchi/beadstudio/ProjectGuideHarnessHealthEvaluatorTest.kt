package com.yiyunchi.beadstudio

import com.yiyunchi.beadstudio.agent.guide.ProjectGuideHarnessHealthEvaluator
import com.yiyunchi.beadstudio.agent.guide.RuleBasedProjectGuideAgent
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Test

class ProjectGuideHarnessHealthEvaluatorTest {
    @Test
    fun evaluate_buildsReadableSummaryFromRunner() = runBlocking {
        val health = ProjectGuideHarnessHealthEvaluator.evaluate(
            generator = RuleBasedProjectGuideAgent()
        )

        assertEquals(3, health.totalCases)
        assertEquals(3, health.passingCases)
        assertEquals("Harness：3/3 个默认样例通过", health.summaryLabel)
    }
}
