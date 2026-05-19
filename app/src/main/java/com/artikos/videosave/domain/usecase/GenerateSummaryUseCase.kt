package com.artikos.videosave.domain.usecase

import com.artikos.videosave.core.util.AppResult
import com.artikos.videosave.domain.model.VideoAnalysis
import com.artikos.videosave.domain.model.VideoPlatform
import com.artikos.videosave.domain.model.VideoType
import com.artikos.videosave.domain.repository.SummaryRepository
import javax.inject.Inject

class AnalyzeVideoUseCase @Inject constructor(
    private val summaryRepository: SummaryRepository
) {
    suspend operator fun invoke(
        title: String,
        platform: VideoPlatform,
        userNote: String,
        hintVideoType: VideoType?
    ): AppResult<VideoAnalysis> =
        summaryRepository.analyzeVideo(title, platform, userNote, hintVideoType)
}
