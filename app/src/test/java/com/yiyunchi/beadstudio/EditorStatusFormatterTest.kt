package com.yiyunchi.beadstudio

import com.yiyunchi.beadstudio.ui.editor.EditorStatusFormatter
import org.junit.Assert.assertEquals
import org.junit.Test

class EditorStatusFormatterTest {
    @Test
    fun loadAndSaveMessages_areReadable() {
        assertEquals("作品加载失败，请稍后重试。", EditorStatusFormatter.loadFailureMessage())
        assertEquals("目标作品不存在或已被删除", EditorStatusFormatter.missingProjectMessage())
        assertEquals("自动保存失败：修改仍停留在当前会话中", EditorStatusFormatter.saveFailureMessage())
        assertEquals("自动保存失败：当前作品已不存在", EditorStatusFormatter.missingProjectSaveMessage())
    }

    @Test
    fun guideFailureMessages_coverValidationAndRuntimeCases() {
        assertEquals(
            "说明生成未通过校验：标题不能为空",
            EditorStatusFormatter.guideValidationFailureMessage("标题不能为空")
        )
        assertEquals(
            "说明生成失败，已保留当前画布和上一版说明",
            EditorStatusFormatter.guideUnexpectedFailureMessage()
        )
    }
}
