package com.artikos.videosave.ui.screen.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.artikos.videosave.domain.model.VideoEntry
import com.artikos.videosave.domain.repository.VideoRepository
import com.artikos.videosave.domain.usecase.DeleteVideoUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetailViewModel @Inject constructor(
    private val videoRepository: VideoRepository,
    private val deleteVideoUseCase: DeleteVideoUseCase
) : ViewModel() {

    private val _video = MutableStateFlow<VideoEntry?>(null)
    val video: StateFlow<VideoEntry?> = _video.asStateFlow()

    fun loadVideo(id: String) {
        viewModelScope.launch {
            videoRepository.refreshVideos()
            _video.value = videoRepository.observeVideos().first().find { it.id == id }
        }
    }

    fun deleteVideo(id: String, onDone: () -> Unit) {
        viewModelScope.launch {
            deleteVideoUseCase(id)
            onDone()
        }
    }
}
