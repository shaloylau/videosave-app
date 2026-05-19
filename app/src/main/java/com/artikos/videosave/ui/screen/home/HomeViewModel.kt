package com.artikos.videosave.ui.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.artikos.videosave.domain.model.VideoEntry
import com.artikos.videosave.domain.model.VideoPlatform
import com.artikos.videosave.domain.model.VideoType
import com.artikos.videosave.domain.repository.VideoRepository
import com.artikos.videosave.domain.usecase.DeleteVideoUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class HomeUiState {
    object Loading : HomeUiState()
    data class Success(val videos: List<VideoEntry>) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val videoRepository: VideoRepository,
    private val deleteVideoUseCase: DeleteVideoUseCase
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedPlatform = MutableStateFlow<VideoPlatform?>(null)
    val selectedPlatform: StateFlow<VideoPlatform?> = _selectedPlatform.asStateFlow()

    private val _selectedVideoType = MutableStateFlow<VideoType?>(null)
    val selectedVideoType: StateFlow<VideoType?> = _selectedVideoType.asStateFlow()

    /** Counts per platform from the full unfiltered list. */
    val platformCounts: StateFlow<Map<VideoPlatform, Int>> = videoRepository.observeVideos()
        .map { videos -> videos.groupBy { it.platform }.mapValues { it.value.size } }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyMap()
        )

    /**
     * Counts per VideoType for the currently selected platform.
     * Only types with at least one video are included.
     * Reacts to platform changes so the submenu stays in sync.
     */
    val videoTypeCounts: StateFlow<Map<VideoType, Int>> = combine(
        videoRepository.observeVideos(),
        _selectedPlatform
    ) { videos, platform ->
        val filtered = if (platform != null) videos.filter { it.platform == platform } else videos
        filtered.groupBy { it.videoType }.mapValues { it.value.size }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyMap()
    )

    val uiState: StateFlow<HomeUiState> = combine(
        videoRepository.observeVideos(),
        _searchQuery,
        _selectedPlatform,
        _selectedVideoType
    ) { videos, query, platform, videoType ->
        var filtered = videos
        if (platform != null)   filtered = filtered.filter { it.platform == platform }
        if (videoType != null)  filtered = filtered.filter { it.videoType == videoType }
        if (query.isNotBlank()) filtered = filtered.filter {
            it.title.contains(query, ignoreCase = true) ||
                it.authorName.contains(query, ignoreCase = true)
        }
        HomeUiState.Success(filtered) as HomeUiState
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState.Loading
    )

    init {
        viewModelScope.launch {
            videoRepository.refreshVideos()
        }
    }

    fun onSearchChange(query: String) { _searchQuery.value = query }

    fun onPlatformSelect(platform: VideoPlatform?) {
        _selectedPlatform.value = platform
        _selectedVideoType.value = null   // reset category when platform changes
    }

    fun onVideoTypeSelect(type: VideoType?) { _selectedVideoType.value = type }

    fun deleteVideo(id: String) {
        viewModelScope.launch { deleteVideoUseCase(id) }
    }
}
