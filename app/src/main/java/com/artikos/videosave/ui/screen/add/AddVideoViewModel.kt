package com.artikos.videosave.ui.screen.add

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.artikos.videosave.core.util.AppResult
import com.artikos.videosave.core.util.PlatformDetector
import com.artikos.videosave.domain.model.VideoPlatform
import com.artikos.videosave.domain.model.VideoType
import com.artikos.videosave.domain.usecase.AddVideoUseCase
import com.artikos.videosave.ui.navigation.Screen
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class SaveState {
    object Idle : SaveState()
    object Loading : SaveState()
    object Success : SaveState()
    data class Error(val message: String) : SaveState()
}

@HiltViewModel
class AddVideoViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val addVideoUseCase: AddVideoUseCase
) : ViewModel() {

    var urlInput by mutableStateOf(
        savedStateHandle.get<String>(Screen.Add.ARG_SHARED_URL) ?: ""
    )
        private set

    var manualTitle by mutableStateOf("")
        private set

    var userNote by mutableStateOf("")
        private set

    /**
     * null = let Gemini auto-detect the category.
     * non-null = user manually chose a category (Gemini respects it).
     */
    var selectedVideoType by mutableStateOf<VideoType?>(null)
        private set

    val detectedPlatform: VideoPlatform
        get() = PlatformDetector.detect(urlInput)

    private val _saveState = MutableStateFlow<SaveState>(SaveState.Idle)
    val saveState: StateFlow<SaveState> = _saveState.asStateFlow()

    fun onUrlChange(value: String) {
        urlInput = value
        if (_saveState.value is SaveState.Error) _saveState.value = SaveState.Idle
    }

    fun onManualTitleChange(value: String) { manualTitle = value }

    fun onNoteChange(value: String) { userNote = value }

    /** Pass null to switch back to AI auto-detection. */
    fun onVideoTypeChange(type: VideoType?) { selectedVideoType = type }

    fun onSave() {
        if (urlInput.isBlank()) {
            _saveState.value = SaveState.Error("Ingresa una URL válida")
            return
        }
        viewModelScope.launch {
            _saveState.value = SaveState.Loading
            val result = addVideoUseCase(
                url = urlInput.trim(),
                userNote = userNote.trim(),
                videoType = selectedVideoType,   // null → Gemini auto-detects
                manualTitle = manualTitle.trim().takeIf { it.isNotBlank() }
            )
            _saveState.value = when (result) {
                is AppResult.Success -> SaveState.Success
                is AppResult.Error -> SaveState.Error(result.message)
                else -> SaveState.Error("Error inesperado")
            }
        }
    }
}
