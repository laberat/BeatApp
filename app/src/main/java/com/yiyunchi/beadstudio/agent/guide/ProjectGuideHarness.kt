package com.yiyunchi.beadstudio.agent.guide

object ProjectGuideHarness {
    fun evaluate(
        input: ProjectGuideAgentInput,
        output: ProjectGuideAgentOutput
    ): ProjectGuideHarnessResult {
        val issues = buildList {
            if (output.title.isBlank()) {
                add(GuideValidationIssue("title", "标题不能为空。"))
            }
            if (output.summary.isBlank()) {
                add(GuideValidationIssue("summary", "摘要不能为空。"))
            }
            if (!output.summary.contains(input.projectName) && !output.summary.contains("${input.gridSize}x${input.gridSize}")) {
                add(GuideValidationIssue("summary", "摘要至少要锚定作品名或画布尺寸。"))
            }
            if (output.steps.size !in 3..6) {
                add(GuideValidationIssue("steps", "步骤数量应在 3 到 6 条之间。"))
            }
            if (output.steps.any { step -> step.isBlank() }) {
                add(GuideValidationIssue("steps", "步骤内容不能为空白。"))
            }
            if (output.warnings.size > 3) {
                add(GuideValidationIssue("warnings", "提醒最多保留 3 条。"))
            }
            if (output.materials != input.colorUsage) {
                add(GuideValidationIssue("materials", "材料清单必须与作品统计真值完全一致。"))
            }
        }

        return ProjectGuideHarnessResult(
            isPassing = issues.isEmpty(),
            issues = issues
        )
    }
}
