package com.example.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.SeedWallpapers
import com.example.data.WallpaperCategory
import com.example.data.WallpaperItem

@Entity(tableName = "wallpapers")
data class WallpaperEntity(
    @PrimaryKey val id: String,
    val title: String,
    val artist: String,
    val categoryKey: String,
    val thumbUrl: String?,
    val fullUrl: String?,
    val isBundled: Boolean,
    val cachedFilePath: String?,
    val isCached: Boolean,
    val cachedBytes: Long,
    val isFavorite: Boolean,
    val favoritedAt: Long,
    val width: Int,
    val height: Int,
    val page: Int,
    val sortOrder: Int,
    val addedAt: Long
) {
    fun toDomain(): WallpaperItem = WallpaperItem(
        id = id,
        title = title,
        artist = artist,
        category = WallpaperCategory.fromKey(categoryKey),
        thumbUrl = thumbUrl,
        fullUrl = fullUrl,
        localResId = if (isBundled) SeedWallpapers.drawableForId(id) else null,
        isBundled = isBundled,
        cachedFilePath = cachedFilePath,
        isCached = isCached || isBundled,
        cachedBytes = cachedBytes,
        isFavorite = isFavorite,
        favoritedAt = favoritedAt,
        width = width,
        height = height,
        addedAt = addedAt
    )
}
