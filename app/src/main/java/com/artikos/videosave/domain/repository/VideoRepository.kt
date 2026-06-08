package com.artikos.videosave.domain.repository

import com.artikos.videosave.core.util.AppResult
import com.artikos.videosave.domain.model.VideoEntry
import com.artikos.videosave.domain.model.VideoMetadata
import kotlinx.coroutines.flow.Flow

interface VideoRepository {
    fun observeVideos(): Flow<List<VideoEntry>>
    suspend fun refreshVideos()
    suspend fun addVideo(entry: VideoEntry)
    suspend fun updateVideo(entry: VideoEntry)
    suspend fun deleteVideo(id: String)
    suspend fun fetchMetadata(url: String): AppResult<VideoMetadata>
}
