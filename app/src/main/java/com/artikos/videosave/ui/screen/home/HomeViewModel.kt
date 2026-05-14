package com.artikos.videosave.ui.screen.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.artikos.videosave.domain.model.VideoEntry
import com.artikos.videosave.domain.repository.VideoRepository
import com.artikos.videosave.domain.usecase.DeleteVideoUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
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

    val uiState: StateFlow<HomeUiState> = videoRepository.observeVideos()
        .map { HomeUiState.Success(it) as HomeUiState }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState.Loading
        )

    init {
        viewModelScope.launch {
            videoRepository.refreshVideos()
        }
    }

    fun deleteVideo(id: String) {
        viewModelScope.launch {
            deleteVideoUseCase(id)
        }
    }
}
