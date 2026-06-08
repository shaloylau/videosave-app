package com.artikos.videosave.domain.usecase

import com.artikos.videosave.core.util.AppResult
import com.artikos.videosave.core.util.PlatformDetector
import com.artikos.videosave.domain.model.VideoAnalysis
import com.artikos.videosave.domain.model.VideoEntry
import com.artikos.videosave.domain.model.VideoType
import com.artikos.videosave.domain.repository.VideoRepository
import java.util.UUID
import javax.inject.Inject

class AddVideoUseCase @Inject constructor(
    private val videoRepository: VideoRepository,
    private val fetchMetadata: FetchVideoMetadataUseCase,
    private val analyzeVideo: AnalyzeVideoUseCase
) {
    /**
     * @param videoType null → Gemini auto-detects the category.
     *                  non-null → category is forced; Gemini only writes the summary.
     */
    suspend operator fun invoke(
        url: String,
        userNote: String,
        videoType: VideoType?,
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
                // Si hay título manual del usuario, usarlo
                val manual = manualTitle?.trim()?.takeIf { it.isNotBlank() }
                if (manual != null) {
                    title = manual
                    authorName = ""
                    thumbnailUrl = null
                    isTitleManual = true
                } else {
                    // No hay título automático ni manual → pedir al usuario que lo escriba
                    val errorMsg = (metadataResult as? AppResult.Error)?.message
                        ?: "No se pudo obtener el título. Por favor escríbelo manualmente."
                    return AppResult.Error(errorMsg)
                }
            }
        }

        val analysisResult = analyzeVideo(title, platform, userNote, videoType)
        val analysis: VideoAnalysis = when (analysisResult) {
            is AppResult.Success -> analysisResult.data
            else -> VideoAnalysis(
                videoType = videoType ?: VideoType.OTRO,
                summary = "Resumen no disponible."
            )
        }

        val entry = VideoEntry(
            id = UUID.randomUUID().toString(),
            url = url.trim(),
            platform = platform,
            title = title,
            authorName = authorName,
            thumbnailUrl = thumbnailUrl,
            userNote = userNote.trim(),
            aiSummary = analysis.summary,
            savedAt = System.currentTimeMillis(),
            isTitleManual = isTitleManual,
            videoType = analysis.videoType
        )

        videoRepository.addVideo(entry)
        return AppResult.Success(entry)
    }
}
