package com.artikos.videosave.domain.usecase

import com.artikos.videosave.domain.model.VideoEntry
import com.artikos.videosave.domain.repository.VideoRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAllVideosUseCase @Inject constructor(
    private val videoRepository: VideoRepository
) {
    operator fun invoke(): Flow<List<VideoEntry>> = videoRepository.observeVideos()
}
