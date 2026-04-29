package com.yiyunchi.beadstudio

import com.yiyunchi.beadstudio.agent.guide.GuideColorUsage
import com.yiyunchi.beadstudio.agent.guide.ProjectGuideHarness
import com.yiyunchi.beadstudio.agent.guide.RuleBasedProjectGuideAgent
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test

class RuleBasedProjectGuideAgentTest {
    @Test
    fun generatedGuide_passesHarness() = runBlocking {
        val input = TestGuideInputs.sampleProjectGuideInput()

        val output = RuleBasedProjectGuideAgent().generate(input)
        val result = ProjectGuideHarness.evaluate(input, output)

        assertTrue(result.issues.joinToString { it.message }, result.isPassing)
    }
}
