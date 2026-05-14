package com.artikos.videosave.domain.usecase

import com.artikos.videosave.core.util.AppResult
import com.artikos.videosave.domain.model.VideoPlatform
import com.artikos.videosave.domain.repository.SummaryRepository
import javax.inject.Inject

class GenerateSummaryUseCase @Inject constructor(
    private val summaryRepository: SummaryRepository
) {
    suspend operator fun invoke(
        title: String,
        platform: VideoPlatform,
        userNote: String
    ): AppResult<String> = summaryRepository.generateSummary(title, platform, userNote)
}
