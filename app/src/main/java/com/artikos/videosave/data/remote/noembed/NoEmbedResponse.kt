package com.artikos.videosave.data.remote.noembed

import com.google.gson.annotations.SerializedName

data class NoEmbedResponse(
    @SerializedName("title")         val title: String?,
    @SerializedName("author_name")   val authorName: String?,
    @SerializedName("thumbnail_url") val thumbnailUrl: String?,
    @SerializedName("error")         val error: String?
)
