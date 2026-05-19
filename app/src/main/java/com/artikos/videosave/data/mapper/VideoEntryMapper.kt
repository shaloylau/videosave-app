package com.artikos.videosave.data.mapper

import com.artikos.videosave.data.model.VideoEntryDto
import com.artikos.videosave.domain.model.VideoEntry
import com.artikos.videosave.domain.model.VideoPlatform
import com.artikos.videosave.domain.model.VideoType
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VideoEntryMapper @Inject constructor() {

    fun dtoToDomain(dto: VideoEntryDto): VideoEntry = VideoEntry(
        id = dto.id,
        url = dto.url,
        platform = runCatching { VideoPlatform.valueOf(dto.platform) }
            .getOrDefault(VideoPlatform.UNKNOWN),
        title = dto.title,
        authorName = dto.authorName,
        thumbnailUrl = dto.thumbnailUrl,
        userNote = dto.userNote,
        aiSummary = dto.aiSummary,
        savedAt = dto.savedAt,
        isTitleManual = dto.isTitleManual,
        videoType = VideoType.fromName(dto.videoType)
    )

    fun domainToDto(domain: VideoEntry): VideoEntryDto = VideoEntryDto(
        id = domain.id,
        url = domain.url,
        platform = domain.platform.name,
        title = domain.title,
        authorName = domain.authorName,
        thumbnailUrl = domain.thumbnailUrl,
        userNote = domain.userNote,
        aiSummary = domain.aiSummary,
        savedAt = domain.savedAt,
        isTitleManual = domain.isTitleManual,
        videoType = domain.videoType.name
    )
}
