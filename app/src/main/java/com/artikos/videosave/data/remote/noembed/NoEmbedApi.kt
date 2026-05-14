package com.artikos.videosave.data.remote.noembed

import retrofit2.http.GET
import retrofit2.http.Query

interface NoEmbedApi {
    @GET("embed")
    suspend fun fetchMetadata(
        @Query("url") videoUrl: String
    ): NoEmbedResponse
}
