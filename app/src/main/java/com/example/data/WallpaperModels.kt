package com.example.data

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.R

enum class WallpaperCategory(val key: String, @param:StringRes val labelRes: Int) {
    ALL("all", R.string.category_all),
    CURATED("curated", R.string.category_curated),
    NATURE("nature", R.string.category_nature),
    ARCHITECTURE("architecture", R.string.category_architecture),
    MINIMAL("minimal", R.string.category_minimal),
    MONOCHROME("monochrome", R.string.category_monochrome);

    companion object {
        fun fromKey(key: String): WallpaperCategory =
            entries.firstOrNull { it.key == key } ?: ALL
    }
}

enum class WallpaperTarget(@param:StringRes val labelRes: Int) {
    BOTH(R.string.target_both),
    HOME(R.string.target_home),
    LOCK(R.string.target_lock)
}

data class WallpaperItem(
    val id: String,
    val title: String,
    val artist: String,
    val category: WallpaperCategory,
    val thumbUrl: String?,
    val fullUrl: String?,
    @param:DrawableRes val localResId: Int? = null,
    val isBundled: Boolean = false,
    val cachedFilePath: String? = null,
    val isCached: Boolean = false,
    val cachedBytes: Long = 0L,
    val isFavorite: Boolean = false,
    val favoritedAt: Long = 0L,
    val width: Int = 1440,
    val height: Int = 2560,
    val addedAt: Long = 0L
) {
    /**
     * Preferred model to pass to Coil for thumbnail grid rendering.
     * Prioritizes bundled resources and verified local cached files so offline rendering is instant.
     */
    val gridImageModel: Any?
        get() = when {
            localResId != null -> localResId
            isCached && !cachedFilePath.isNullOrBlank() -> java.io.File(cachedFilePath)
            else -> thumbUrl ?: fullUrl
        }

    /**
     * Preferred model for full-screen detail preview.
     */
    val fullImageModel: Any?
        get() = when {
            localResId != null -> localResId
            isCached && !cachedFilePath.isNullOrBlank() -> java.io.File(cachedFilePath)
            else -> fullUrl ?: thumbUrl
        }

    val isOfflineReady: Boolean
        get() = isBundled || (isCached && !cachedFilePath.isNullOrBlank())

    val resolutionLabel: String
        get() = if (isBundled) "QHD+ • Local" else "${width}×${height}"
}

data class CacheStats(
    val bundledCount: Int = 0,
    val downloadedCount: Int = 0,
    val downloadedBytes: Long = 0L,
    val imageCacheBytes: Long = 0L
) {
    val totalOfflineCount: Int get() = bundledCount + downloadedCount
    val totalBytes: Long get() = downloadedBytes + imageCacheBytes
}

sealed class ApplyResult {
    data class Success(val target: WallpaperTarget) : ApplyResult()
    data class Error(val message: String? = null) : ApplyResult()
}
