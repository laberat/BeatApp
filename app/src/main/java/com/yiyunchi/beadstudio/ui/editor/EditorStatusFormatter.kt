package com.yiyunchi.beadstudio.ui.editor

object EditorStatusFormatter {
    const val loadFailureHint = "作品加载失败，请返回作品列表后重试。"
    const val missingProjectHint = "没有找到这个作品，请返回作品列表刷新。"

    fun loadFailureMessage(): String = "作品加载失败，请稍后重试。"

    fun missingProjectMessage(): String = "目标作品不存在或已被删除"

    fun saveFailureMessage(): String = "自动保存失败：修改仍停留在当前会话中"

    fun missingProjectSaveMessage(): String = "自动保存失败：当前作品已不存在"

    fun guideValidationFailureMessage(issueMessage: String): String {
        return "说明生成未通过校验：$issueMessage"
    }

    fun guideUnexpectedFailureMessage(): String {
        return "说明生成失败，已保留当前画布和上一版说明"
    }
}
