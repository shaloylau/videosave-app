package com.artikos.videosave.domain.usecase

import com.artikos.videosave.core.util.AppResult
import com.artikos.videosave.domain.model.VideoMetadata
import com.artikos.videosave.domain.repository.VideoRepository
import javax.inject.Inject

class FetchVideoMetadataUseCase @Inject constructor(
    private val videoRepository: VideoRepository
) {
    suspend operator fun invoke(url: String): AppResult<VideoMetadata> =
        videoRepository.fetchMetadata(url)
}
