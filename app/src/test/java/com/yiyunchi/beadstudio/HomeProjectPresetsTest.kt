package com.yiyunchi.beadstudio

import com.yiyunchi.beadstudio.ui.home.HomeProjectPresets
import org.junit.Assert.assertEquals
import org.junit.Test

class HomeProjectPresetsTest {
    @Test
    fun defaultProjectName_includesGridSize() {
        assertEquals("未命名作品 32x32", HomeProjectPresets.defaultProjectName(32))
    }

    @Test
    fun gridSizeHint_returnsExpectedCopy() {
        assertEquals("适合第一次尝试，完成速度最快。", HomeProjectPresets.gridSizeHint(16))
        assertEquals("适合细节更多的图片模板。", HomeProjectPresets.gridSizeHint(48))
    }
}
