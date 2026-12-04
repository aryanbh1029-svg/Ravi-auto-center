package com.example.core.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Durable, app-private photo storage for vehicles and inventory spare parts.
 * Copies picked gallery photos into internal storage with safe downscaling so
 * temporary Photo Picker URIs never break after app restarts.
 */
object MediaPhotoStore {

    private const val PHOTOS_DIR = "photos"
    private const val MAX_IMAGE_DIMENSION = 1280
    private const val JPEG_QUALITY = 85

    data class CameraCaptureTarget(
        val file: File,
        val contentUri: Uri
    )

    private fun photosDirectory(context: Context): File {
        val dir = File(context.applicationContext.filesDir, PHOTOS_DIR)
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    /**
     * Creates a scoped FileProvider target inside app-private storage for TakePicture().
     */
    fun createCameraCaptureTarget(context: Context, prefix: String): CameraCaptureTarget {
        val safePrefix = prefix.filter { it.isLetterOrDigit() || it == '_' }.ifBlank { "photo" }
        val file = File(
            photosDirectory(context),
            "${safePrefix}_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}.jpg"
        )
        val uri = FileProvider.getUriForFile(
            context.applicationContext,
            "${context.applicationContext.packageName}.fileprovider",
            file
        )
        return CameraCaptureTarget(file = file, contentUri = uri)
    }

    /**
     * Imports a photo from a zero-permission Android Photo Picker URI into app-private storage,
     * downscaling oversized images to avoid memory bloat.
     */
    suspend fun importPickedPhoto(
        context: Context,
        sourceUri: Uri,
        prefix: String
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val appCtx = context.applicationContext
            val safePrefix = prefix.filter { it.isLetterOrDigit() || it == '_' }.ifBlank { "photo" }
            val destFile = File(
                photosDirectory(appCtx),
                "${safePrefix}_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(8)}.jpg"
            )

            // First pass: decode bounds only
            val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            appCtx.contentResolver.openInputStream(sourceUri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOptions)
            }

            if (boundsOptions.outWidth <= 0 || boundsOptions.outHeight <= 0) {
                throw IllegalArgumentException("Unable to read selected image")
            }

            // Second pass: decode sampled bitmap
            val decodeOptions = BitmapFactory.Options().apply {
                inSampleSize = calculateInSampleSize(
                    boundsOptions.outWidth,
                    boundsOptions.outHeight,
                    MAX_IMAGE_DIMENSION
                )
            }
            val bitmap = appCtx.contentResolver.openInputStream(sourceUri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOptions)
            } ?: throw IllegalStateException("Unable to decode selected image")

            try {
                val scaled = scaleDownIfNeeded(bitmap, MAX_IMAGE_DIMENSION)
                try {
                    FileOutputStream(destFile).use { out ->
                        scaled.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
                    }
                } finally {
                    if (scaled !== bitmap) scaled.recycle()
                }
            } finally {
                bitmap.recycle()
            }

            destFile.absolutePath
        }
    }

    /**
     * Optimizes a freshly captured camera photo in-place so stored files remain compact.
     */
    suspend fun optimizeCapturedFile(file: File): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            if (!file.exists() || file.length() <= 0L) {
                throw IllegalStateException("Captured photo file is empty")
            }
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, bounds)
            if (bounds.outWidth > MAX_IMAGE_DIMENSION || bounds.outHeight > MAX_IMAGE_DIMENSION) {
                val opts = BitmapFactory.Options().apply {
                    inSampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, MAX_IMAGE_DIMENSION)
                }
                val decoded = BitmapFactory.decodeFile(file.absolutePath, opts)
                if (decoded != null) {
                    try {
                        val scaled = scaleDownIfNeeded(decoded, MAX_IMAGE_DIMENSION)
                        try {
                            FileOutputStream(file).use { out ->
                                scaled.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
                            }
                        } finally {
                            if (scaled !== decoded) scaled.recycle()
                        }
                    } finally {
                        decoded.recycle()
                    }
                }
            }
            file.absolutePath
        }
    }

    /**
     * Safely deletes a local photo file only if it lives inside our app-private photos directory.
     */
    fun deletePhotoIfOwned(context: Context, photoPath: String?) {
        if (photoPath.isNullOrBlank()) return
        runCatching {
            val photosRoot = photosDirectory(context).canonicalFile
            val candidate = File(photoPath).canonicalFile
            if (candidate.path.startsWith(photosRoot.path + File.separator) && candidate.exists()) {
                candidate.delete()
            }
        }
    }

    fun exists(photoPath: String?): Boolean {
        if (photoPath.isNullOrBlank()) return false
        return runCatching { File(photoPath).let { it.exists() && it.length() > 0L } }.getOrDefault(false)
    }

    private fun calculateInSampleSize(width: Int, height: Int, maxDim: Int): Int {
        var sample = 1
        var w = width
        var h = height
        while (w / 2 >= maxDim && h / 2 >= maxDim) {
            w /= 2
            h /= 2
            sample *= 2
        }
        return sample
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
        val maxSide = maxOf(bitmap.width, bitmap.height)
        if (maxSide <= maxDim) return bitmap
        val ratio = maxDim.toFloat() / maxSide.toFloat()
        val targetW = (bitmap.width * ratio).toInt().coerceAtLeast(1)
        val targetH = (bitmap.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }
}
