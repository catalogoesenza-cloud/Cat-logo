package com.example.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object ProductPhotoStorage {
    private const val DIR_NAME = "product_photos"
    private const val MAX_DIMENSION = 1080

    suspend fun savePickedPhoto(context: Context, sourceUri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, DIR_NAME).apply { mkdirs() }
            val destFile = File(dir, "esenza_${UUID.randomUUID().toString().take(8)}.jpg")

            val rawBytes = context.contentResolver.openInputStream(sourceUri)?.use { it.readBytes() }
                ?: return@withContext null

            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, boundsOpts)

            if (boundsOpts.outWidth > 0 && boundsOpts.outHeight > 0) {
                var sampleSize = 1
                while (boundsOpts.outWidth / sampleSize > MAX_DIMENSION ||
                    boundsOpts.outHeight / sampleSize > MAX_DIMENSION
                ) {
                    sampleSize *= 2
                }
                val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                val bitmap = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOpts)
                if (bitmap != null) {
                    FileOutputStream(destFile).use { out ->
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
                    }
                    bitmap.recycle()
                    return@withContext Uri.fromFile(destFile).toString()
                }
            }

            // Fallback: copy raw stream bytes directly
            FileOutputStream(destFile).use { out -> out.write(rawBytes) }
            Uri.fromFile(destFile).toString()
        }.getOrNull()
    }
}
