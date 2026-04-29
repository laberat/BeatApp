package com.yiyunchi.beadstudio

import com.yiyunchi.beadstudio.agent.guide.GuideTextGenerationResult
import com.yiyunchi.beadstudio.agent.guide.ProjectGuideHarness
import com.yiyunchi.beadstudio.agent.guide.ProjectGuidePromptFactory
import com.yiyunchi.beadstudio.agent.guide.ProjectGuideStructuredParser
import com.yiyunchi.beadstudio.agent.guide.SimulatedPromptGuideTextModelGateway
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test

class SimulatedPromptGuideTextModelGatewayTest {
    @Test
    fun gateway_roundTripsPromptIntoHarnessPassingOutput() = runBlocking {
        val input = TestGuideInputs.sampleProjectGuideInput(
            projectName = "晚霞胸针",
            gridSize = 16
        )
        val prompt = ProjectGuidePromptFactory.build(input)
        val rawResponse = SimulatedPromptGuideTextModelGateway().generateText(prompt)
        val output = ProjectGuideStructuredParser.parse(
            (rawResponse as GuideTextGenerationResult.Success).text
        )
        val result = ProjectGuideHarness.evaluate(input, output)

        assertTrue(result.issues.joinToString { it.message }, result.isPassing)
    }
}
