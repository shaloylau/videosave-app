package com.artikos.videosave.data.local

import com.artikos.videosave.data.model.VideoEntryDto
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VideoLocalDataSource @Inject constructor(
    private val storage: JsonStorageManager
) {
    suspend fun getAll(): List<VideoEntryDto> = storage.readAll()

    suspend fun insert(entry: VideoEntryDto) {
        val current = storage.readAll().toMutableList()
        current.add(0, entry)
        storage.writeAll(current)
    }

    suspend fun delete(id: String) {
        val updated = storage.readAll().filter { it.id != id }
        storage.writeAll(updated)
    }

    suspend fun update(entry: VideoEntryDto) {
        val current = storage.readAll().toMutableList()
        val index = current.indexOfFirst { it.id == entry.id }
        if (index >= 0) {
            current[index] = entry
            storage.writeAll(current)
        }
    }
}
