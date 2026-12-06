package com.example.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayInputStream
import java.io.File
import java.io.FileOutputStream
import java.util.UUID

object ProductPhotoStorage {
    private const val DIR_NAME = "product_photos"
    private const val MAX_DIMENSION = 1080

    suspend fun savePickedPhoto(context: Context, sourceUri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val dir = File(context.filesDir, DIR_NAME).apply { mkdirs() }
            val destFile = File(
                dir,
                "esenza_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.jpg",
            )

            // Prefer ImageDecoder on Android 9+ because it handles HEIC, WebP, EXIF rotation & large streams safely
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val decoded = runCatching {
                    val source = ImageDecoder.createSource(context.contentResolver, sourceUri)
                    ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                        val w = info.size.width
                        val h = info.size.height
                        if (w > MAX_DIMENSION || h > MAX_DIMENSION) {
                            val scale = MAX_DIMENSION.toFloat() / maxOf(w, h).toFloat()
                            decoder.setTargetSize(
                                (w * scale).toInt().coerceAtLeast(1),
                                (h * scale).toInt().coerceAtLeast(1),
                            )
                        }
                        decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    }
                }.getOrNull()
                if (decoded != null) {
                    FileOutputStream(destFile).use { out ->
                        decoded.compress(Bitmap.CompressFormat.JPEG, 88, out)
                    }
                    decoded.recycle()
                    return@withContext Uri.fromFile(destFile).toString()
                }
            }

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
                val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size, decodeOpts)
                if (decoded != null) {
                    val rotated = applyExifOrientation(decoded, rawBytes)
                    FileOutputStream(destFile).use { out ->
                        rotated.compress(Bitmap.CompressFormat.JPEG, 88, out)
                    }
                    if (rotated !== decoded) decoded.recycle()
                    rotated.recycle()
                    return@withContext Uri.fromFile(destFile).toString()
                }
            }

            // Fallback: copy raw stream bytes directly
            FileOutputStream(destFile).use { out -> out.write(rawBytes) }
            Uri.fromFile(destFile).toString()
        }.getOrNull()
    }

    private fun applyExifOrientation(bitmap: Bitmap, bytes: ByteArray): Bitmap {
        val orientation = runCatching {
            ByteArrayInputStream(bytes).use { stream ->
                ExifInterface(stream).getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_NORMAL,
                )
            }
        }.getOrDefault(ExifInterface.ORIENTATION_NORMAL)

        val degrees = when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
        if (degrees == 0f) return bitmap
        val matrix = Matrix().apply { postRotate(degrees) }
        return Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    }
}
