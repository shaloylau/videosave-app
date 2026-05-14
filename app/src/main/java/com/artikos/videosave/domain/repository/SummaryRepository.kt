package com.artikos.videosave.domain.repository

import com.artikos.videosave.core.util.AppResult
import com.artikos.videosave.domain.model.VideoPlatform

interface SummaryRepository {
    suspend fun generateSummary(
        title: String,
        platform: VideoPlatform,
        userNote: String
    ): AppResult<String>
}
