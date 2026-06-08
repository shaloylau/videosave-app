package com.artikos.videosave.ui.screen.settings

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.artikos.videosave.data.local.JsonStorageManager
import com.artikos.videosave.data.model.VideoEntryDto
import com.artikos.videosave.domain.model.VideoEntry
import com.artikos.videosave.domain.model.VideoPlatform
import com.artikos.videosave.domain.model.VideoType
import com.artikos.videosave.domain.repository.VideoRepository
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class NodeCheck { CHECKED, UNCHECKED, INDETERMINATE }

sealed class ExportImportStatus {
    object Idle : ExportImportStatus()
    object Loading : ExportImportStatus()
    data class Success(val message: String) : ExportImportStatus()
    data class Error(val message: String) : ExportImportStatus()
}

@HiltViewModel
class ExportImportViewModel @Inject constructor(
    private val storage: JsonStorageManager,
    private val repository: VideoRepository,
    private val gson: Gson
) : ViewModel() {

    private var initialized = false

    val allVideos: StateFlow<List<VideoEntry>> = repository.observeVideos()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    var selectedIds by mutableStateOf<Set<String>>(emptySet())
        private set

    var expandedPlatforms by mutableStateOf<Set<VideoPlatform>>(emptySet())
        private set

    var expandedCategories by mutableStateOf<Set<String>>(emptySet())
        private set

    var status by mutableStateOf<ExportImportStatus>(ExportImportStatus.Idle)
        private set

    init {
        viewModelScope.launch { repository.refreshVideos() }
        viewModelScope.launch {
            allVideos.collect { videos ->
                if (!initialized && videos.isNotEmpty()) {
                    selectedIds = videos.map { it.id }.toSet()
                    initialized = true
                }
            }
        }
    }

    // ── Selection ──────────────────────────────────────────────────────────

    fun toggleVideo(id: String) {
        selectedIds = if (id in selectedIds) selectedIds - id else selectedIds + id
    }

    fun togglePlatform(platform: VideoPlatform) {
        val ids = allVideos.value.filter { it.platform == platform }.map { it.id }.toSet()
        selectedIds = if (ids.all { it in selectedIds }) selectedIds - ids else selectedIds + ids
    }

    fun toggleCategory(platform: VideoPlatform, type: VideoType) {
        val ids = allVideos.value
            .filter { it.platform == platform && it.videoType == type }
            .map { it.id }.toSet()
        selectedIds = if (ids.all { it in selectedIds }) selectedIds - ids else selectedIds + ids
    }

    fun selectAll() { selectedIds = allVideos.value.map { it.id }.toSet() }
    fun deselectAll() { selectedIds = emptySet() }

    // ── Expand / collapse ──────────────────────────────────────────────────

    fun togglePlatformExpand(platform: VideoPlatform) {
        expandedPlatforms = if (platform in expandedPlatforms)
            expandedPlatforms - platform else expandedPlatforms + platform
    }

    fun toggleCategoryExpand(platform: VideoPlatform, type: VideoType) {
        val key = "${platform.name}_${type.name}"
        expandedCategories = if (key in expandedCategories)
            expandedCategories - key else expandedCategories + key
    }

    fun isCategoryExpanded(platform: VideoPlatform, type: VideoType): Boolean =
        "${platform.name}_${type.name}" in expandedCategories

    // ── Check state helpers ────────────────────────────────────────────────

    fun platformCheckState(platform: VideoPlatform): NodeCheck {
        val ids = allVideos.value.filter { it.platform == platform }.map { it.id }
        if (ids.isEmpty()) return NodeCheck.UNCHECKED
        return when (ids.count { it in selectedIds }) {
            0 -> NodeCheck.UNCHECKED
            ids.size -> NodeCheck.CHECKED
            else -> NodeCheck.INDETERMINATE
        }
    }

    fun categoryCheckState(platform: VideoPlatform, type: VideoType): NodeCheck {
        val ids = allVideos.value
            .filter { it.platform == platform && it.videoType == type }
            .map { it.id }
        if (ids.isEmpty()) return NodeCheck.UNCHECKED
        return when (ids.count { it in selectedIds }) {
            0 -> NodeCheck.UNCHECKED
            ids.size -> NodeCheck.CHECKED
            else -> NodeCheck.INDETERMINATE
        }
    }

    // ── Export ─────────────────────────────────────────────────────────────

    fun exportJson(context: Context, uri: Uri) {
        viewModelScope.launch {
            status = ExportImportStatus.Loading
            try {
                val allEntries = storage.readAll()
                val entries = if (selectedIds.isEmpty()) allEntries
                              else allEntries.filter { it.id in selectedIds }
                val json = gson.toJson(entries)
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(json.toByteArray(Charsets.UTF_8))
                }
                val n = entries.size
                status = ExportImportStatus.Success(
                    "✅ $n ${if (n == 1) "video exportado" else "videos exportados"} correctamente"
                )
            } catch (e: Exception) {
                status = ExportImportStatus.Error("❌ Error al exportar: ${e.localizedMessage}")
            }
        }
    }

    // ── Import ─────────────────────────────────────────────────────────────

    fun importJson(context: Context, uri: Uri, replace: Boolean) {
        viewModelScope.launch {
            status = ExportImportStatus.Loading
            try {
                val json = context.contentResolver.openInputStream(uri)
                    ?.use { it.bufferedReader().readText() }
                    ?: throw Exception("No se pudo leer el archivo")

                val type = object : TypeToken<List<VideoEntryDto>>() {}.type
                val imported: List<VideoEntryDto> = gson.fromJson(json, type)
                    ?: throw Exception("El archivo no tiene el formato correcto")

                if (replace) {
                    storage.writeAll(imported)
                    val n = imported.size
                    status = ExportImportStatus.Success(
                        "✅ Lista reemplazada con $n ${if (n == 1) "video" else "videos"}"
                    )
                } else {
                    val current = storage.readAll()
                    val existingIds = current.map { it.id }.toSet()
                    val toAdd = imported.filter { it.id !in existingIds }
                    storage.writeAll(current + toAdd)
                    val skipped = imported.size - toAdd.size
                    status = ExportImportStatus.Success(
                        when {
                            toAdd.isEmpty() -> "ℹ️ No hay videos nuevos ($skipped ya existían)"
                            skipped > 0 -> "✅ ${toAdd.size} videos añadidos ($skipped duplicados omitidos)"
                            else -> "✅ ${toAdd.size} ${if (toAdd.size == 1) "video añadido" else "videos añadidos"}"
                        }
                    )
                }
                repository.refreshVideos()
            } catch (e: Exception) {
                status = ExportImportStatus.Error("❌ Error al importar: ${e.localizedMessage}")
            }
        }
    }

    fun clearStatus() { status = ExportImportStatus.Idle }
}
