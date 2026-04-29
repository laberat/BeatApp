package com.yiyunchi.beadstudio

import com.yiyunchi.beadstudio.agent.guide.ProjectGuideStructuredParser
import org.junit.Assert.assertEquals
import org.junit.Test

class ProjectGuideStructuredParserTest {
    @Test
    fun parse_readsStructuredBlocks() {
        val output = ProjectGuideStructuredParser.parse(
            """
                TITLE: 星星杯垫制作准备
                SUMMARY: 这份星星杯垫 32x32 作品已经整理好材料统计。
                MATERIALS:
                - 莓果红|40
                - 杏子黄|22
                STEPS:
                - 先备料。
                - 先铺外轮廓。
                - 再检查细节。
                WARNINGS:
                - 先把相近颜色分开。
            """.trimIndent()
        )

        assertEquals("星星杯垫制作准备", output.title)
        assertEquals(2, output.materials.size)
        assertEquals("莓果红", output.materials.first().colorName)
        assertEquals(3, output.steps.size)
        assertEquals(1, output.warnings.size)
    }
}
