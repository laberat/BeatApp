package com.yiyunchi.beadstudio

import com.yiyunchi.beadstudio.agent.guide.ProjectGuideGenerator
import com.yiyunchi.beadstudio.agent.guide.ResilientProjectGuideGenerator
import com.yiyunchi.beadstudio.agent.guide.RuleBasedProjectGuideAgent
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ResilientProjectGuideGeneratorTest {
    @Test
    fun fallbackGenerator_isUsedWhenPrimaryFails() = runBlocking {
        val input = TestGuideInputs.sampleProjectGuideInput(projectName = "回退测试")
        val generator = ResilientProjectGuideGenerator(
            primary = object : ProjectGuideGenerator {
                override suspend fun generate(input: com.yiyunchi.beadstudio.agent.guide.ProjectGuideAgentInput)
                    : com.yiyunchi.beadstudio.agent.guide.ProjectGuideAgentOutput {
                    error("primary failed")
                }
            },
            fallback = RuleBasedProjectGuideAgent()
        )

        val output = generator.generate(input)

        assertTrue(output.title.contains("回退测试"))
        assertEquals(input.colorUsage, output.materials)
    }
}
