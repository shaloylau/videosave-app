package com.artikos.videosave.domain.model

data class VideoEntry(
    val id: String,
    val url: String,
    val platform: VideoPlatform,
    val title: String,
    val authorName: String,
    val thumbnailUrl: String?,
    val userNote: String,
    val aiSummary: String,
    val savedAt: Long,
    val isTitleManual: Boolean,
    val videoType: VideoType = VideoType.OTRO
)
