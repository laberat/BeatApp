package com.yiyunchi.beadstudio.agent.guide

data class GuideColorUsage(
    val colorName: String,
    val count: Int
)

data class ProjectGuideAgentInput(
    val projectName: String,
    val gridSize: Int,
    val filledCellCount: Int,
    val totalCellCount: Int,
    val colorUsage: List<GuideColorUsage>
)

data class ProjectGuideAgentOutput(
    val title: String,
    val summary: String,
    val materials: List<GuideColorUsage>,
    val steps: List<String>,
    val warnings: List<String>
)

data class GuideValidationIssue(
    val field: String,
    val message: String
)

data class ProjectGuideHarnessResult(
    val isPassing: Boolean,
    val issues: List<GuideValidationIssue>
)
