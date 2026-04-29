package com.yiyunchi.beadstudio.agent.guide

class ResilientProjectGuideGenerator(
    private val primary: ProjectGuideGenerator,
    private val fallback: ProjectGuideGenerator
) : ProjectGuideGenerator {
    override suspend fun generate(input: ProjectGuideAgentInput): ProjectGuideAgentOutput {
        return runCatching {
            primary.generate(input)
        }.getOrElse {
            fallback.generate(input)
        }
    }
}
