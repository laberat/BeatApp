package com.yiyunchi.beadstudio.importer

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri

object AndroidImageDecoder {
    fun decodeBitmap(
        contentResolver: ContentResolver,
        uri: Uri
    ): Bitmap {
        val options = BitmapFactory.Options().apply {
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        contentResolver.openInputStream(uri).use { inputStream ->
            requireNotNull(inputStream) { "Unable to open selected image." }
            return BitmapFactory.decodeStream(inputStream, null, options)
                ?: error("Unable to decode selected image.")
        }
    }

    fun toRawImage(bitmap: Bitmap): RawImage {
        val pixels = IntArray(bitmap.width * bitmap.height)
        bitmap.getPixels(
            pixels,
            0,
            bitmap.width,
            0,
            0,
            bitmap.width,
            bitmap.height
        )
        return RawImage(
            width = bitmap.width,
            height = bitmap.height,
            pixels = pixels
        )
    }
}
