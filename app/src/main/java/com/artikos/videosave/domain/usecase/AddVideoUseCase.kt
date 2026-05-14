package com.artikos.videosave.domain.usecase

import com.artikos.videosave.core.util.AppResult
import com.artikos.videosave.core.util.PlatformDetector
import com.artikos.videosave.domain.model.VideoEntry
import com.artikos.videosave.domain.repository.VideoRepository
import java.util.UUID
import javax.inject.Inject

class AddVideoUseCase @Inject constructor(
    private val videoRepository: VideoRepository,
    private val fetchMetadata: FetchVideoMetadataUseCase,
    private val generateSummary: GenerateSummaryUseCase
) {
    suspend operator fun invoke(
        url: String,
        userNote: String,
        manualTitle: String? = null
    ): AppResult<VideoEntry> {
        val platform = PlatformDetector.detect(url)

        val metadataResult = fetchMetadata(url)
        val title: String
        val authorName: String
        val thumbnailUrl: String?
        val isTitleManual: Boolean

        when (metadataResult) {
            is AppResult.Success -> {
                title = metadataResult.data.title
                authorName = metadataResult.data.authorName
                thumbnailUrl = metadataResult.data.thumbnailUrl
                isTitleManual = false
            }
            else -> {
                title = manualTitle?.trim()?.takeIf { it.isNotBlank() }
                    ?: "Video de ${platform.displayName}"
                authorName = ""
                thumbnailUrl = null
                isTitleManual = manualTitle?.trim()?.isNotBlank() == true
            }
        }

        val summaryResult = generateSummary(title, platform, userNote)
        val aiSummary = (summaryResult as? AppResult.Success)?.data ?: "Resumen no disponible."

        val entry = VideoEntry(
            id = UUID.randomUUID().toString(),
            url = url.trim(),
            platform = platform,
            title = title,
            authorName = authorName,
            thumbnailUrl = thumbnailUrl,
            userNote = userNote.trim(),
            aiSummary = aiSummary,
            savedAt = System.currentTimeMillis(),
            isTitleManual = isTitleManual
        )

        videoRepository.addVideo(entry)
        return AppResult.Success(entry)
    }
}
