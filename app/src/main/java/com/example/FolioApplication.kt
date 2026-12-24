package com.example

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import coil.disk.DiskCache
import coil.memory.MemoryCache
import coil.request.CachePolicy
import com.example.data.WallpaperApplier
import com.example.data.WallpaperCacheManager
import com.example.data.WallpaperRepository
import com.example.data.db.FolioDatabase
import com.example.data.remote.PicsumApi
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.io.File
import java.util.concurrent.TimeUnit

class AppContainer(application: Application) {
    val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(25, TimeUnit.SECONDS)
        .writeTimeout(25, TimeUnit.SECONDS)
        .build()

    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val picsumApi: PicsumApi = Retrofit.Builder()
        .baseUrl(PicsumApi.BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()
        .create(PicsumApi::class.java)

    private val database: FolioDatabase = FolioDatabase.getInstance(application)
    val cacheManager: WallpaperCacheManager = WallpaperCacheManager(application, okHttpClient)
    private val applier: WallpaperApplier = WallpaperApplier(application, cacheManager)

    val repository: WallpaperRepository = WallpaperRepository(
        dao = database.wallpaperDao(),
        api = picsumApi,
        cacheManager = cacheManager,
        applier = applier
    )
}

class FolioApplication : Application(), ImageLoaderFactory {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .okHttpClient(container.okHttpClient)
            .memoryCache {
                MemoryCache.Builder(this)
                    .maxSizePercent(0.25)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(File(cacheDir, WallpaperCacheManager.COIL_CACHE_DIR))
                    .maxSizeBytes(250L * 1024L * 1024L) // 250 MB persistent offline disk cache
                    .build()
            }
            .memoryCachePolicy(CachePolicy.ENABLED)
            .diskCachePolicy(CachePolicy.ENABLED)
            .networkCachePolicy(CachePolicy.ENABLED)
            .respectCacheHeaders(false) // Guarantee images remain cached offline even if CDN sends short TTL
            .crossfade(true)
            .build()
    }
}
