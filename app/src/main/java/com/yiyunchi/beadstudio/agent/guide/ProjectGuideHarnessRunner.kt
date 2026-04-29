package com.yiyunchi.beadstudio.agent.guide

data class ProjectGuideHarnessCase(
    val name: String,
    val input: ProjectGuideAgentInput
)

data class ProjectGuideHarnessCaseResult(
    val caseName: String,
    val isPassing: Boolean,
    val issues: List<GuideValidationIssue>
)

data class ProjectGuideHarnessRunReport(
    val totalCases: Int,
    val passingCases: Int,
    val caseResults: List<ProjectGuideHarnessCaseResult>
) {
    val failingCases: Int
        get() = totalCases - passingCases
}

object ProjectGuideHarnessRunner {
    fun defaultCases(): List<ProjectGuideHarnessCase> {
        return listOf(
            ProjectGuideHarnessCase(
                name = "小尺寸胸针",
                input = ProjectGuideAgentInput(
                    projectName = "云朵胸针",
                    gridSize = 16,
                    filledCellCount = 36,
                    totalCellCount = 256,
                    colorUsage = listOf(
                        GuideColorUsage("湖水蓝", 16),
                        GuideColorUsage("杏子黄", 12),
                        GuideColorUsage("夜幕蓝", 8)
                    )
                )
            ),
            ProjectGuideHarnessCase(
                name = "多颜色杯垫",
                input = ProjectGuideAgentInput(
                    projectName = "花束杯垫",
                    gridSize = 32,
                    filledCellCount = 180,
                    totalCellCount = 1024,
                    colorUsage = listOf(
                        GuideColorUsage("莓果红", 56),
                        GuideColorUsage("杏子黄", 48),
                        GuideColorUsage("豆叶绿", 42),
                        GuideColorUsage("湖水蓝", 34)
                    )
                )
            ),
            ProjectGuideHarnessCase(
                name = "大色块挂件",
                input = ProjectGuideAgentInput(
                    projectName = "星空挂件",
                    gridSize = 32,
                    filledCellCount = 120,
                    totalCellCount = 1024,
                    colorUsage = listOf(
                        GuideColorUsage("夜幕蓝", 72),
                        GuideColorUsage("湖水蓝", 30),
                        GuideColorUsage("杏子黄", 18)
                    )
                )
            )
        )
    }

    suspend fun run(
        generator: ProjectGuideGenerator,
        cases: List<ProjectGuideHarnessCase> = defaultCases()
    ): ProjectGuideHarnessRunReport {
        val caseResults = cases.map { testCase ->
            val output = generator.generate(testCase.input)
            val result = ProjectGuideHarness.evaluate(testCase.input, output)
            ProjectGuideHarnessCaseResult(
                caseName = testCase.name,
                isPassing = result.isPassing,
                issues = result.issues
            )
        }

        return ProjectGuideHarnessRunReport(
            totalCases = caseResults.size,
            passingCases = caseResults.count { it.isPassing },
            caseResults = caseResults
        )
    }
}
