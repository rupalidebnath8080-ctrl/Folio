package com.example.data

import androidx.annotation.DrawableRes
import com.example.R
import com.example.data.db.WallpaperEntity

object SeedWallpapers {
    const val ID_ALPINE_DUSK = "sig_alpine_dusk"
    const val ID_DUNE_AMBER = "sig_dune_amber"
    const val ID_OBSIDIAN_WAVES = "sig_obsidian_waves"
    const val ID_MIST_CANOPY = "sig_mist_canopy"

    private val drawableMap: Map<String, Int> = mapOf(
        ID_ALPINE_DUSK to R.drawable.img_wall_alpine_dusk_1798126466161,
        ID_DUNE_AMBER to R.drawable.img_wall_dune_amber_1798126465641,
        ID_OBSIDIAN_WAVES to R.drawable.img_wall_obsidian_waves_1798126466976,
        ID_MIST_CANOPY to R.drawable.img_wall_mist_canopy_1798126465970
    )

    @DrawableRes
    fun drawableForId(id: String): Int? = drawableMap[id]

    fun seedEntities(now: Long = System.currentTimeMillis()): List<WallpaperEntity> = listOf(
        WallpaperEntity(
            id = ID_OBSIDIAN_WAVES,
            title = "Obsidian Silk",
            artist = "Folio Studio",
            categoryKey = WallpaperCategory.MINIMAL.key,
            thumbUrl = null,
            fullUrl = null,
            isBundled = true,
            cachedFilePath = null,
            isCached = true,
            cachedBytes = 0L,
            isFavorite = false,
            favoritedAt = 0L,
            width = 1440,
            height = 2560,
            page = 0,
            sortOrder = 0,
            addedAt = now - 4000L
        ),
        WallpaperEntity(
            id = ID_ALPINE_DUSK,
            title = "Alpine Blue Hour",
            artist = "Folio Studio",
            categoryKey = WallpaperCategory.NATURE.key,
            thumbUrl = null,
            fullUrl = null,
            isBundled = true,
            cachedFilePath = null,
            isCached = true,
            cachedBytes = 0L,
            isFavorite = false,
            favoritedAt = 0L,
            width = 1440,
            height = 2560,
            page = 0,
            sortOrder = 1,
            addedAt = now - 3000L
        ),
        WallpaperEntity(
            id = ID_DUNE_AMBER,
            title = "Amber Ridge",
            artist = "Folio Studio",
            categoryKey = WallpaperCategory.MINIMAL.key,
            thumbUrl = null,
            fullUrl = null,
            isBundled = true,
            cachedFilePath = null,
            isCached = true,
            cachedBytes = 0L,
            isFavorite = false,
            favoritedAt = 0L,
            width = 1440,
            height = 2560,
            page = 0,
            sortOrder = 2,
            addedAt = now - 2000L
        ),
        WallpaperEntity(
            id = ID_MIST_CANOPY,
            title = "Nordic Mist",
            artist = "Folio Studio",
            categoryKey = WallpaperCategory.NATURE.key,
            thumbUrl = null,
            fullUrl = null,
            isBundled = true,
            cachedFilePath = null,
            isCached = true,
            cachedBytes = 0L,
            isFavorite = false,
            favoritedAt = 0L,
            width = 1440,
            height = 2560,
            page = 0,
            sortOrder = 3,
            addedAt = now - 1000L
        )
    )
}
