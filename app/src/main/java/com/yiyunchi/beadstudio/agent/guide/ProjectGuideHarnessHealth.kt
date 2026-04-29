package com.yiyunchi.beadstudio.agent.guide

data class ProjectGuideHarnessHealth(
    val passingCases: Int,
    val totalCases: Int
) {
    val summaryLabel: String
        get() = "Harness：$passingCases/$totalCases 个默认样例通过"
}

object ProjectGuideHarnessHealthEvaluator {
    suspend fun evaluate(
        generator: ProjectGuideGenerator
    ): ProjectGuideHarnessHealth {
        val report = ProjectGuideHarnessRunner.run(generator)
        return ProjectGuideHarnessHealth(
            passingCases = report.passingCases,
            totalCases = report.totalCases
        )
    }
}
