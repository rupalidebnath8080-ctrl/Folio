package com.example.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileOutputStream

data class CachedFileInfo(
    val filePath: String,
    val sizeBytes: Long
)

class WallpaperCacheManager(
    private val context: Context,
    private val okHttpClient: OkHttpClient
) {
    private val cacheFolder: File
        get() = File(context.filesDir, "offline_wallpapers").apply {
            if (!exists()) mkdirs()
        }

    private val coilCacheFolder: File
        get() = File(context.cacheDir, COIL_CACHE_DIR)

    fun fileForId(id: String): File {
        val safeName = id.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        return File(cacheFolder, "$safeName.jpg")
    }

    suspend fun downloadAndCache(id: String, url: String): Result<CachedFileInfo> =
        withContext(Dispatchers.IO) {
            runCatching {
                val targetFile = fileForId(id)
                if (targetFile.exists() && targetFile.length() > 1024L) {
                    return@runCatching CachedFileInfo(targetFile.absolutePath, targetFile.length())
                }

                val tempFile = File(cacheFolder, "${targetFile.name}.tmp")
                val request = Request.Builder()
                    .url(url)
                    .get()
                    .build()

                okHttpClient.newCall(request).execute().use { response ->
                    if (!response.isSuccessful) {
                        throw IllegalStateException("HTTP ${response.code} downloading wallpaper")
                    }
                    val body = response.body
                        ?: throw IllegalStateException("Empty image response")

                    body.byteStream().use { input ->
                        FileOutputStream(tempFile).use { output ->
                            input.copyTo(output, bufferSize = 16 * 1024)
                            output.fd.sync()
                        }
                    }
                }

                if (tempFile.length() < 1024L) {
                    tempFile.delete()
                    throw IllegalStateException("Downloaded image is invalid")
                }

                if (targetFile.exists()) targetFile.delete()
                if (!tempFile.renameTo(targetFile)) {
                    tempFile.copyTo(targetFile, overwrite = true)
                    tempFile.delete()
                }

                CachedFileInfo(
                    filePath = targetFile.absolutePath,
                    sizeBytes = targetFile.length()
                )
            }
        }

    suspend fun deleteCachedFile(filePath: String?) = withContext(Dispatchers.IO) {
        if (!filePath.isNullOrBlank()) {
            runCatching {
                val file = File(filePath)
                if (file.exists()) file.delete()
            }
        }
    }

    suspend fun clearAllDownloadedFiles() = withContext(Dispatchers.IO) {
        runCatching {
            cacheFolder.listFiles()?.forEach { file ->
                if (file.isFile) file.delete()
            }
        }
        runCatching {
            coilCacheFolder.deleteRecursively()
        }
    }

    suspend fun calculateCoilCacheBytes(): Long = withContext(Dispatchers.IO) {
        directorySize(coilCacheFolder)
    }

    private fun directorySize(dir: File): Long {
        if (!dir.exists()) return 0L
        var total = 0L
        dir.walkTopDown().forEach { file ->
            if (file.isFile) total += file.length()
        }
        return total
    }

    companion object {
        const val COIL_CACHE_DIR = "folio_image_cache"

        fun formatBytes(bytes: Long): String {
            if (bytes <= 0L) return "0 MB"
            val kb = bytes / 1024.0
            val mb = kb / 1024.0
            return when {
                mb >= 100.0 -> "${mb.toInt()} MB"
                mb >= 1.0 -> String.format(java.util.Locale.US, "%.1f MB", mb)
                else -> "${kb.toInt().coerceAtLeast(1)} KB"
            }
        }
    }
}
