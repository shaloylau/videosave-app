package com.artikos.videosave.domain.repository

import com.artikos.videosave.core.util.AppResult
import com.artikos.videosave.domain.model.VideoPlatform
import com.artikos.videosave.domain.model.VideoAnalysis
import com.artikos.videosave.domain.model.VideoType

interface SummaryRepository {
    /**
     * Analyzes a video using Gemini and returns both the detected category and a summary.
     *
     * @param hintVideoType When non-null, the category is forced and Gemini only generates
     *                      the summary. When null, Gemini auto-detects the best category.
     */
    suspend fun analyzeVideo(
        title: String,
        platform: VideoPlatform,
        userNote: String,
        hintVideoType: VideoType?
    ): AppResult<VideoAnalysis>
}
