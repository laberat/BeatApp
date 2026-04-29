package com.yiyunchi.beadstudio.export

import android.content.Context
import android.graphics.Bitmap
import java.io.File
import java.io.FileOutputStream

class AndroidProjectImageExporter(
    private val context: Context
) {
    fun exportPng(
        projectName: String,
        renderedImage: RenderedGridImage,
        timestampMillis: Long = System.currentTimeMillis()
    ): File {
        val bitmap = Bitmap.createBitmap(
            renderedImage.pixels,
            renderedImage.width,
            renderedImage.height,
            Bitmap.Config.ARGB_8888
        )

        val exportDirectory = File(
            context.getExternalFilesDir(android.os.Environment.DIRECTORY_PICTURES),
            "exports"
        ).apply {
            mkdirs()
        }
        val outputFile = File(
            exportDirectory,
            ProjectExportRenderer.suggestFileName(
                projectName = projectName,
                timestampMillis = timestampMillis
            )
        )

        FileOutputStream(outputFile).use { outputStream ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, outputStream)
            outputStream.flush()
        }

        return outputFile
    }
}
