package com.yiyunchi.beadstudio

import com.yiyunchi.beadstudio.ui.importer.ImportProjectNaming
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.TimeZone

class ImportProjectNamingTest {
    @Test
    fun defaultProjectName_includesGridSizeAndTimestamp() {
        val projectName = ImportProjectNaming.defaultProjectName(
            gridSize = 32,
            timestampMillis = 1_777_777_777_000L,
            timeZone = TimeZone.getTimeZone("Asia/Shanghai")
        )

        assertEquals("导入作品 32x32 20260503-1109", projectName)
    }
}
