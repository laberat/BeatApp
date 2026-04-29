package com.yiyunchi.beadstudio

import com.yiyunchi.beadstudio.agent.guide.ProjectGuideAgentInput
import com.yiyunchi.beadstudio.agent.guide.ProjectGuideAgentOutput
import com.yiyunchi.beadstudio.agent.guide.ProjectGuideGenerator
import com.yiyunchi.beadstudio.agent.guide.ProjectGuideHarnessRunner
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProjectGuideHarnessRunnerTest {
    @Test
    fun ruleBasedAgent_passesDefaultHarnessSuite() = runBlocking {
        val report = ProjectGuideHarnessRunner.run(
            generator = com.yiyunchi.beadstudio.agent.guide.RuleBasedProjectGuideAgent()
        )

        assertEquals(report.totalCases, report.passingCases)
        assertTrue(report.caseResults.all { it.isPassing })
    }

    @Test
    fun failingGenerator_isReportedByHarnessRunner() = runBlocking {
        val report = ProjectGuideHarnessRunner.run(
            generator = object : ProjectGuideGenerator {
                override suspend fun generate(input: ProjectGuideAgentInput): ProjectGuideAgentOutput {
                    return ProjectGuideAgentOutput(
                        title = "",
                        summary = "随便写一句。",
                        materials = emptyList(),
                        steps = listOf("只做一步。"),
                        warnings = listOf("1", "2", "3", "4")
                    )
                }
            }
        )

        assertEquals(report.totalCases, report.failingCases)
        assertTrue(report.caseResults.all { result -> result.issues.isNotEmpty() })
    }
}
