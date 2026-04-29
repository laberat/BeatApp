package com.yiyunchi.beadstudio.agent.guide

object ProjectGuideStructuredParser {
    fun parse(rawText: String): ProjectGuideAgentOutput {
        val lines = rawText.lines().map { line -> line.trim() }

        val title = lines.firstValueAfter("TITLE:")
        val summary = lines.firstValueAfter("SUMMARY:")
        val materials = lines.readBulletedSection("MATERIALS:").mapNotNull { line ->
            val parts = line.removePrefix("-").trim().split("|")
            if (parts.size != 2) return@mapNotNull null
            GuideColorUsage(
                colorName = parts[0].trim(),
                count = parts[1].trim().toIntOrNull() ?: return@mapNotNull null
            )
        }
        val steps = lines.readBulletedSection("STEPS:").map { line ->
            line.removePrefix("-").trim()
        }
        val warnings = lines.readBulletedSection("WARNINGS:").map { line ->
            line.removePrefix("-").trim()
        }

        return ProjectGuideAgentOutput(
            title = title,
            summary = summary,
            materials = materials,
            steps = steps,
            warnings = warnings
        )
    }

    private fun List<String>.firstValueAfter(prefix: String): String {
        return firstOrNull { line -> line.startsWith(prefix) }
            ?.removePrefix(prefix)
            ?.trim()
            .orEmpty()
    }

    private fun List<String>.readBulletedSection(header: String): List<String> {
        val headerIndex = indexOfFirst { line -> line == header }
        if (headerIndex == -1) return emptyList()

        val values = mutableListOf<String>()
        for (index in headerIndex + 1 until size) {
            val line = this[index]
            if (line.endsWith(":") && !line.startsWith("-")) {
                break
            }
            if (line.startsWith("-")) {
                values += line
            }
        }
        return values
    }
}
