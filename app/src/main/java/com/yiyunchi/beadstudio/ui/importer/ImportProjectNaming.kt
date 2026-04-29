package com.yiyunchi.beadstudio.ui.importer

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object ImportProjectNaming {
    fun defaultProjectName(
        gridSize: Int,
        timestampMillis: Long = System.currentTimeMillis(),
        timeZone: TimeZone = TimeZone.getDefault()
    ): String {
        val dateLabel = formatterFor(timeZone).format(Date(timestampMillis))
        return "导入作品 ${gridSize}x$gridSize $dateLabel"
    }

    private fun formatterFor(timeZone: TimeZone): SimpleDateFormat {
        return SimpleDateFormat("yyyyMMdd-HHmm", Locale.getDefault()).apply {
            this.timeZone = timeZone
        }
    }
}
