package com.artikos.videosave.data.local

import android.content.Context
import com.artikos.videosave.data.model.VideoEntryDto
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class JsonStorageManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val gson: Gson
) {
    private val fileName = "videos.json"
    private val mutex = Mutex()

    private fun getFile(): File = File(context.filesDir, fileName)

    suspend fun readAll(): List<VideoEntryDto> = mutex.withLock {
        withContext(Dispatchers.IO) {
            val file = getFile()
            if (!file.exists()) return@withContext emptyList()
            try {
                val json = file.readText(Charsets.UTF_8)
                if (json.isBlank()) return@withContext emptyList()
                val type = object : TypeToken<List<VideoEntryDto>>() {}.type
                gson.fromJson<List<VideoEntryDto>>(json, type) ?: emptyList()
            } catch (e: Exception) {
                emptyList()
            }
        }
    }

    suspend fun writeAll(entries: List<VideoEntryDto>) = mutex.withLock {
        withContext(Dispatchers.IO) {
            val json = gson.toJson(entries)
            // Escritura atómica: escribe a .tmp y luego renombra para evitar corrupción
            val tmpFile = File(context.filesDir, "videos.json.tmp")
            tmpFile.writeText(json, Charsets.UTF_8)
            tmpFile.renameTo(getFile())
        }
    }
}
