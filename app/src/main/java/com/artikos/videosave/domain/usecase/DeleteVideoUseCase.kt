package com.artikos.videosave.domain.usecase

import com.artikos.videosave.domain.repository.VideoRepository
import javax.inject.Inject

class DeleteVideoUseCase @Inject constructor(
    private val videoRepository: VideoRepository
) {
    suspend operator fun invoke(id: String) = videoRepository.deleteVideo(id)
}
