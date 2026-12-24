package com.example.data

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.max

class WallpaperApplier(
    private val context: Context,
    private val cacheManager: WallpaperCacheManager
) {
    suspend fun apply(item: WallpaperItem, target: WallpaperTarget): ApplyResult =
        withContext(Dispatchers.IO) {
            runCatching {
                val wallpaperManager = WallpaperManager.getInstance(context)
                val metrics = context.resources.displayMetrics
                val targetWidth = metrics.widthPixels.coerceAtLeast(720)
                val targetHeight = metrics.heightPixels.coerceAtLeast(1280)

                val decodedBitmap = decodeSourceBitmap(item, targetWidth, targetHeight)
                    ?: throw IllegalStateException("Unable to decode wallpaper image")

                val preparedBitmap = centerCropBitmap(decodedBitmap, targetWidth, targetHeight)
                if (preparedBitmap !== decodedBitmap) {
                    decodedBitmap.recycle()
                }

                try {
                    val flags = when (target) {
                        WallpaperTarget.HOME -> WallpaperManager.FLAG_SYSTEM
                        WallpaperTarget.LOCK -> WallpaperManager.FLAG_LOCK
                        WallpaperTarget.BOTH -> WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
                    }
                    wallpaperManager.setBitmap(preparedBitmap, null, true, flags)
                } finally {
                    preparedBitmap.recycle()
                }

                ApplyResult.Success(target)
            }.getOrElse { error ->
                ApplyResult.Error(error.message)
            }
        }

    private suspend fun decodeSourceBitmap(
        item: WallpaperItem,
        reqWidth: Int,
        reqHeight: Int
    ): Bitmap? {
        // 1. Bundled signature drawable
        val localResId = item.localResId
        if (localResId != null) {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeResource(context.resources, localResId, bounds)
            val opts = BitmapFactory.Options().apply {
                inSampleSize = calculateInSampleSize(bounds, reqWidth, reqHeight)
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            return BitmapFactory.decodeResource(context.resources, localResId, opts)
        }

        // 2. Existing offline cached file
        val cachedPath = item.cachedFilePath
        if (!cachedPath.isNullOrBlank()) {
            val cachedFile = File(cachedPath)
            if (cachedFile.exists() && cachedFile.length() > 1024L) {
                return decodeFileSafely(cachedFile, reqWidth, reqHeight)
            }
        }

        // 3. Download into offline cache on demand so applying also caches it!
        val downloadUrl = item.fullUrl ?: item.thumbUrl ?: return null
        val downloaded = cacheManager.downloadAndCache(item.id, downloadUrl).getOrNull() ?: return null
        return decodeFileSafely(File(downloaded.filePath), reqWidth, reqHeight)
    }

    private fun decodeFileSafely(file: File, reqWidth: Int, reqHeight: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        val opts = BitmapFactory.Options().apply {
            inSampleSize = calculateInSampleSize(bounds, reqWidth, reqHeight)
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        return BitmapFactory.decodeFile(file.absolutePath, opts)
    }

    private fun calculateInSampleSize(
        options: BitmapFactory.Options,
        reqWidth: Int,
        reqHeight: Int
    ): Int {
        val height = options.outHeight
        val width = options.outWidth
        var inSampleSize = 1

        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2
            while ((halfHeight / inSampleSize) >= reqHeight &&
                (halfWidth / inSampleSize) >= reqWidth
            ) {
                inSampleSize *= 2
            }
        }
        return inSampleSize.coerceAtLeast(1)
    }

    private fun centerCropBitmap(source: Bitmap, targetWidth: Int, targetHeight: Int): Bitmap {
        if (source.width == targetWidth && source.height == targetHeight) return source

        val scale = max(
            targetWidth.toFloat() / source.width.toFloat(),
            targetHeight.toFloat() / source.height.toFloat()
        )
        val dx = (targetWidth - source.width * scale) * 0.5f
        val dy = (targetHeight - source.height * scale) * 0.5f

        val output = Bitmap.createBitmap(targetWidth, targetHeight, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(output)
        val matrix = Matrix().apply {
            setScale(scale, scale)
            postTranslate(dx, dy)
        }
        val paint = Paint(Paint.FILTER_BITMAP_FLAG or Paint.DITHER_FLAG)
        canvas.drawBitmap(source, matrix, paint)
        return output
    }
}
