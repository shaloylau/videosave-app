package com.artikos.videosave.data.model

data class VideoEntryDto(
    val id: String,
    val url: String,
    val platform: String,
    val title: String,
    val authorName: String,
    val thumbnailUrl: String?,
    val userNote: String,
    val aiSummary: String,
    val savedAt: Long,
    val isTitleManual: Boolean,
    val videoType: String = "OTRO"
)
