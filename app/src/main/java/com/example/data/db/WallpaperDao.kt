package com.example.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface WallpaperDao {
    @Query("SELECT * FROM wallpapers ORDER BY isBundled DESC, page ASC, sortOrder ASC")
    fun observeAll(): Flow<List<WallpaperEntity>>

    @Query("SELECT * FROM wallpapers WHERE isFavorite = 1 ORDER BY favoritedAt DESC")
    fun observeFavorites(): Flow<List<WallpaperEntity>>

    @Query("SELECT * FROM wallpapers WHERE isBundled = 1 OR isCached = 1 ORDER BY isBundled DESC, favoritedAt DESC, addedAt DESC")
    fun observeOffline(): Flow<List<WallpaperEntity>>

    @Query("SELECT * FROM wallpapers WHERE id = :id LIMIT 1")
    fun observeById(id: String): Flow<WallpaperEntity?>

    @Query("SELECT * FROM wallpapers WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): WallpaperEntity?

    @Query("SELECT * FROM wallpapers WHERE isBundled = 0 AND isCached = 1")
    suspend fun getDownloadedCached(): List<WallpaperEntity>

    @Query("SELECT * FROM wallpapers WHERE isFavorite = 1 AND isBundled = 0 AND isCached = 0")
    suspend fun getUncachedFavorites(): List<WallpaperEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIgnoreAll(items: List<WallpaperEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(item: WallpaperEntity)

    @Query("UPDATE wallpapers SET isFavorite = :isFavorite, favoritedAt = :favoritedAt WHERE id = :id")
    suspend fun updateFavorite(id: String, isFavorite: Boolean, favoritedAt: Long)

    @Query("UPDATE wallpapers SET isCached = :isCached, cachedFilePath = :filePath, cachedBytes = :bytes WHERE id = :id")
    suspend fun updateCacheStatus(id: String, isCached: Boolean, filePath: String?, bytes: Long)

    @Query("UPDATE wallpapers SET isCached = 0, cachedFilePath = NULL, cachedBytes = 0 WHERE isBundled = 0")
    suspend fun clearDownloadedCacheFlags()

    @Query("SELECT MAX(page) FROM wallpapers WHERE isBundled = 0")
    suspend fun getMaxRemotePage(): Int?
}
