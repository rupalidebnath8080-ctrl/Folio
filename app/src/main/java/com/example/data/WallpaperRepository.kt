package com.example.data

import com.example.data.db.WallpaperDao
import com.example.data.db.WallpaperEntity
import com.example.data.remote.PicsumApi
import com.example.data.remote.PicsumPhotoDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.io.File

class WallpaperRepository(
    private val dao: WallpaperDao,
    private val api: PicsumApi,
    private val cacheManager: WallpaperCacheManager,
    private val applier: WallpaperApplier
) {
    val allWallpapers: Flow<List<WallpaperItem>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    val favoriteWallpapers: Flow<List<WallpaperItem>> =
        dao.observeFavorites().map { list -> list.map { it.toDomain() } }

    val offlineWallpapers: Flow<List<WallpaperItem>> =
        dao.observeOffline().map { list -> list.map { it.toDomain() } }

    fun observeWallpaper(id: String): Flow<WallpaperItem?> =
        dao.observeById(id).map { it?.toDomain() }

    suspend fun ensureSeeded() = withContext(Dispatchers.IO) {
        dao.insertIgnoreAll(SeedWallpapers.seedEntities())
        verifyCachedFilesExist()
    }

    private suspend fun verifyCachedFilesExist() {
        val cached = dao.getDownloadedCached()
        cached.forEach { entity ->
            val path = entity.cachedFilePath
            if (path.isNullOrBlank() || !File(path).exists()) {
                dao.updateCacheStatus(entity.id, isCached = false, filePath = null, bytes = 0L)
            }
        }
    }

    suspend fun fetchPage(page: Int, limit: Int = 24): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val remote = api.listPhotos(page = page, limit = limit)
            val now = System.currentTimeMillis()
            val entities = remote.mapIndexed { index, dto ->
                dto.toEntity(page = page, sortOrder = index, addedAt = now)
            }
            dao.insertIgnoreAll(entities)
            entities.size
        }
    }

    suspend fun getNextPageToFetch(): Int = withContext(Dispatchers.IO) {
        (dao.getMaxRemotePage() ?: 0) + 1
    }

    suspend fun toggleFavorite(item: WallpaperItem) = withContext(Dispatchers.IO) {
        val newFav = !item.isFavorite
        val timestamp = if (newFav) System.currentTimeMillis() else 0L
        dao.updateFavorite(item.id, newFav, timestamp)
        // Proactively cache favorited remote images offline so favorites work seamlessly without internet.
        if (newFav && !item.isBundled && !item.isOfflineReady) {
            cacheWallpaper(item)
        }
    }

    suspend fun cacheWallpaper(item: WallpaperItem): Result<Long> = withContext(Dispatchers.IO) {
        if (item.isBundled) return@withContext Result.success(0L)
        val url = item.fullUrl ?: item.thumbUrl
            ?: return@withContext Result.failure(IllegalArgumentException("No remote URL"))

        cacheManager.downloadAndCache(item.id, url).map { info ->
            dao.updateCacheStatus(
                id = item.id,
                isCached = true,
                filePath = info.filePath,
                bytes = info.sizeBytes
            )
            info.sizeBytes
        }
    }

    suspend fun removeCachedWallpaper(item: WallpaperItem) = withContext(Dispatchers.IO) {
        if (item.isBundled) return@withContext
        cacheManager.deleteCachedFile(item.cachedFilePath)
        dao.updateCacheStatus(id = item.id, isCached = false, filePath = null, bytes = 0L)
    }

    suspend fun cacheAllUncachedFavorites(): Int = withContext(Dispatchers.IO) {
        val uncached = dao.getUncachedFavorites()
        var successCount = 0
        uncached.forEach { entity ->
            val result = cacheWallpaper(entity.toDomain())
            if (result.isSuccess) successCount++
        }
        successCount
    }

    suspend fun clearDownloadedCache() = withContext(Dispatchers.IO) {
        cacheManager.clearAllDownloadedFiles()
        dao.clearDownloadedCacheFlags()
    }

    suspend fun getCacheStats(): CacheStats = withContext(Dispatchers.IO) {
        val downloaded = dao.getDownloadedCached()
        val downloadedBytes = downloaded.sumOf { it.cachedBytes }
        val coilBytes = cacheManager.calculateCoilCacheBytes()
        CacheStats(
            bundledCount = SeedWallpapers.seedEntities().size,
            downloadedCount = downloaded.size,
            downloadedBytes = downloadedBytes,
            imageCacheBytes = coilBytes
        )
    }

    suspend fun applyWallpaper(item: WallpaperItem, target: WallpaperTarget): ApplyResult {
        val result = applier.apply(item, target)
        // Sync cache status in Room if applying downloaded a remote image on demand.
        if (result is ApplyResult.Success && !item.isBundled && !item.isOfflineReady) {
            val file = cacheManager.fileForId(item.id)
            if (file.exists() && file.length() > 1024L) {
                dao.updateCacheStatus(
                    id = item.id,
                    isCached = true,
                    filePath = file.absolutePath,
                    bytes = file.length()
                )
            }
        }
        return result
    }

    private fun PicsumPhotoDto.toEntity(page: Int, sortOrder: Int, addedAt: Long): WallpaperEntity {
        val numericId = id.toIntOrNull() ?: sortOrder
        val category = when (numericId % 4) {
            0 -> WallpaperCategory.NATURE
            1 -> WallpaperCategory.ARCHITECTURE
            2 -> WallpaperCategory.MINIMAL
            else -> WallpaperCategory.MONOCHROME
        }
        val isMono = category == WallpaperCategory.MONOCHROME
        val querySuffix = if (isMono) "?grayscale" else ""
        val thumb = "https://picsum.photos/id/$id/600/900$querySuffix"
        val full = "https://picsum.photos/id/$id/1440/2560$querySuffix"
        val cleanTitle = generateGalleryTitle(numericId, category)

        return WallpaperEntity(
            id = "picsum_$id",
            title = cleanTitle,
            artist = author.ifBlank { "Independent Artist" },
            categoryKey = category.key,
            thumbUrl = thumb,
            fullUrl = full,
            isBundled = false,
            cachedFilePath = null,
            isCached = false,
            cachedBytes = 0L,
            isFavorite = false,
            favoritedAt = 0L,
            width = 1440,
            height = 2560,
            page = page,
            sortOrder = sortOrder,
            addedAt = addedAt + sortOrder
        )
    }

    private fun generateGalleryTitle(numericId: Int, category: WallpaperCategory): String {
        val words = when (category) {
            WallpaperCategory.NATURE -> listOf(
                "Silent Valley", "Morning Ridge", "Coastal Drift", "Timber Line",
                "Autumn Mist", "Alpine Light", "Cedar Horizon", "Glass Lake"
            )
            WallpaperCategory.ARCHITECTURE -> listOf(
                "Concrete Study", "Arched Light", "Glass Facade", "Brutalist Line",
                "Courtyard Noon", "Steel Geometry", "Shadow Arcade", "Quiet Terrace"
            )
            WallpaperCategory.MINIMAL -> listOf(
                "Soft Field", "Warm Paper", "Muted Plane", "Horizon Study",
                "Calm Surface", "Pastel Form", "Linen Tone", "Still Edge"
            )
            WallpaperCategory.MONOCHROME -> listOf(
                "Noir Frame", "Silver Grain", "Ash Contour", "Slate Contrast",
                "Charcoal Mist", "Graphite Study", "Ink Horizon", "Shadow Play"
            )
            else -> listOf("Gallery Plate")
        }
        val word = words[Math.floorMod(numericId, words.size)]
        return "$word No. ${numericId % 99 + 1}"
    }
}
