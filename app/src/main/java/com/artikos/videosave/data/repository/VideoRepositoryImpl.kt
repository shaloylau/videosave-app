package com.artikos.videosave.data.repository

import com.artikos.videosave.core.util.AppResult
import com.artikos.videosave.data.local.VideoLocalDataSource
import com.artikos.videosave.data.mapper.VideoEntryMapper
import com.artikos.videosave.data.remote.noembed.NoEmbedApi
import com.artikos.videosave.domain.model.VideoEntry
import com.artikos.videosave.domain.model.VideoMetadata
import com.artikos.videosave.domain.repository.VideoRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VideoRepositoryImpl @Inject constructor(
    private val localDataSource: VideoLocalDataSource,
    private val noEmbedApi: NoEmbedApi,
    private val mapper: VideoEntryMapper
) : VideoRepository {

    private val _videosFlow = MutableStateFlow<List<VideoEntry>>(emptyList())

    override fun observeVideos(): Flow<List<VideoEntry>> = _videosFlow.asStateFlow()

    override suspend fun refreshVideos() {
        _videosFlow.value = localDataSource.getAll().map(mapper::dtoToDomain)
    }

    override suspend fun addVideo(entry: VideoEntry) {
        localDataSource.insert(mapper.domainToDto(entry))
        _videosFlow.value = localDataSource.getAll().map(mapper::dtoToDomain)
    }

    override suspend fun deleteVideo(id: String) {
        localDataSource.delete(id)
        _videosFlow.value = localDataSource.getAll().map(mapper::dtoToDomain)
    }

    override suspend fun fetchMetadata(url: String): AppResult<VideoMetadata> {
        return try {
            val response = noEmbedApi.fetchMetadata(url)
            if (!response.error.isNullOrBlank() || response.title.isNullOrBlank()) {
                AppResult.Error("No se pudieron obtener los metadatos del video")
            } else {
                AppResult.Success(
                    VideoMetadata(
                        title = response.title,
                        authorName = response.authorName.orEmpty(),
                        thumbnailUrl = response.thumbnailUrl
                    )
                )
            }
        } catch (e: Exception) {
            AppResult.Error("Error de red: ${e.localizedMessage}", e)
        }
    }
}
