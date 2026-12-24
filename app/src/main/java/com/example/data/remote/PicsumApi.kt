package com.example.data.remote

import com.squareup.moshi.Json
import retrofit2.http.GET
import retrofit2.http.Query

data class PicsumPhotoDto(
    @param:Json(name = "id") val id: String,
    @param:Json(name = "author") val author: String,
    @param:Json(name = "width") val width: Int,
    @param:Json(name = "height") val height: Int,
    @param:Json(name = "url") val url: String?,
    @param:Json(name = "download_url") val downloadUrl: String
)

interface PicsumApi {
    @GET("v2/list")
    suspend fun listPhotos(
        @Query("page") page: Int,
        @Query("limit") limit: Int = 30
    ): List<PicsumPhotoDto>

    companion object {
        const val BASE_URL = "https://picsum.photos/"
    }
}
