package com.artikos.videosave.data.repository

import com.artikos.videosave.core.util.AppResult
import com.artikos.videosave.core.util.PlatformDetector
import com.artikos.videosave.data.local.VideoLocalDataSource
import com.artikos.videosave.data.mapper.VideoEntryMapper
import com.artikos.videosave.data.remote.noembed.NoEmbedApi
import com.artikos.videosave.domain.model.VideoPlatform
import com.artikos.videosave.domain.model.VideoEntry
import com.artikos.videosave.domain.model.VideoMetadata
import com.artikos.videosave.domain.repository.VideoRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VideoRepositoryImpl @Inject constructor(
    private val localDataSource: VideoLocalDataSource,
    private val noEmbedApi: NoEmbedApi,
    private val mapper: VideoEntryMapper
) : VideoRepository {

    private val _videosFlow = MutableStateFlow<List<VideoEntry>>(emptyList())

    override fun observeVideos(): Flow<List<VideoEntry>> = _videosFlow.asStateFlow()

    override suspend fun refreshVideos() {
        _videosFlow.value = localDataSource.getAll().map(mapper::dtoToDomain)
    }

    override suspend fun addVideo(entry: VideoEntry) {
        localDataSource.insert(mapper.domainToDto(entry))
        _videosFlow.value = localDataSource.getAll().map(mapper::dtoToDomain)
    }

    override suspend fun updateVideo(entry: VideoEntry) {
        localDataSource.update(mapper.domainToDto(entry))
        _videosFlow.value = localDataSource.getAll().map(mapper::dtoToDomain)
    }

    override suspend fun deleteVideo(id: String) {
        localDataSource.delete(id)
        _videosFlow.value = localDataSource.getAll().map(mapper::dtoToDomain)
    }

    override suspend fun fetchMetadata(url: String): AppResult<VideoMetadata> =
        withContext(Dispatchers.IO) {
            when (PlatformDetector.detect(url)) {
                VideoPlatform.TIKTOK -> fetchTikTokMetadata(url)
                VideoPlatform.INSTAGRAM -> fetchSocialMetadata(url, "Instagram")
                VideoPlatform.FACEBOOK -> fetchSocialMetadata(url, "Facebook")
                else -> fetchNoEmbedMetadata(url)
            }
        }

    private suspend fun fetchNoEmbedMetadata(url: String): AppResult<VideoMetadata> {
        return try {
            val response = noEmbedApi.fetchMetadata(url)
            if (!response.error.isNullOrBlank() || response.title.isNullOrBlank()) {
                AppResult.Error("No se pudieron obtener los metadatos del video")
            } else {
                AppResult.Success(
                    VideoMetadata(
                        title = response.title,
                        authorName = response.authorName.orEmpty(),
                        thumbnailUrl = response.thumbnailUrl
                    )
                )
            }
        } catch (e: Exception) {
            AppResult.Error("Error de red: ${e.localizedMessage}", e)
        }
    }

    private suspend fun fetchTikTokMetadata(url: String): AppResult<VideoMetadata> {
        return try {
            // Intento 1: oEmbed oficial de TikTok
            val conn1 = java.net.URL("https://www.tiktok.com/oembed?url=${android.net.Uri.encode(url)}").openConnection() as java.net.HttpURLConnection
            conn1.setRequestProperty("User-Agent", "Mozilla/5.0")
            conn1.connectTimeout = 10000
            conn1.readTimeout = 10000
            conn1.connect()
            val code1 = conn1.responseCode
            val r1 = (if (code1 in 200..299) conn1.inputStream else conn1.errorStream).bufferedReader().readText()
            android.util.Log.d("MetaDebug", "TikTok oEmbed ($code1): ${r1.take(300)}")
            val title1 = Regex("\"title\":\"(.*?)\"").find(r1)?.groupValues?.get(1)?.replace("\\/", "/")
            val author1 = Regex("\"author_name\":\"(.*?)\"").find(r1)?.groupValues?.get(1) ?: ""
            val thumb1 = Regex("\"thumbnail_url\":\"(.*?)\"").find(r1)?.groupValues?.get(1)?.replace("\\/", "/")
            if (!title1.isNullOrBlank() && title1 != "null") {
                return AppResult.Success(VideoMetadata(title = title1, authorName = author1, thumbnailUrl = thumb1))
            }
            // Intento 2: tikwm.com
            val conn2 = java.net.URL("https://www.tikwm.com/api/?url=${android.net.Uri.encode(url)}").openConnection() as java.net.HttpURLConnection
            conn2.setRequestProperty("User-Agent", "Mozilla/5.0")
            conn2.requestMethod = "GET"
            conn2.connectTimeout = 10000
            conn2.readTimeout = 10000
            conn2.connect()
            val r2 = conn2.inputStream.bufferedReader().readText()
            android.util.Log.d("MetaDebug", "TikTok tikwm: ${r2.take(300)}")
            val title2 = Regex("\"title\":\"(.*?)\"").find(r2)?.groupValues?.get(1)?.replace("\\/", "/")
            val author2 = Regex("\"nickname\":\"(.*?)\"").find(r2)?.groupValues?.get(1)
                ?: Regex("\"unique_id\":\"(.*?)\"").find(r2)?.groupValues?.get(1) ?: ""
            val thumb2 = Regex("\"cover\":\"(.*?)\"").find(r2)?.groupValues?.get(1)?.replace("\\/", "/")
            if (!title2.isNullOrBlank() && title2 != "null") {
                AppResult.Success(VideoMetadata(title = title2, authorName = author2, thumbnailUrl = thumb2))
            } else {
                AppResult.Error("No se pudo obtener el título del TikTok. Escríbelo manualmente.")
            }
        } catch (e: Exception) {
            android.util.Log.e("MetaDebug", "TikTok error: ${e.message}", e)
            AppResult.Error("No se pudo obtener el título del TikTok. Escríbelo manualmente.")
        }
    }

    private suspend fun fetchInstagramMetadata(url: String): AppResult<VideoMetadata> =
        fetchSocialMetadata(url, "Instagram")

    private suspend fun fetchSocialMetadata(url: String, platformName: String): AppResult<VideoMetadata> {
        return try {
            // Intento 1: noembed.com
            val conn1 = java.net.URL("https://noembed.com/embed?url=${android.net.Uri.encode(url)}").openConnection() as java.net.HttpURLConnection
            conn1.setRequestProperty("User-Agent", "Mozilla/5.0")
            conn1.connectTimeout = 10000
            conn1.readTimeout = 10000
            conn1.connect()
            val r1 = (if (conn1.responseCode in 200..299) conn1.inputStream else conn1.errorStream).bufferedReader().readText()
            android.util.Log.d("MetaDebug", "$platformName noembed: ${r1.take(300)}")
            val title1 = Regex("\"title\":\"(.*?)\"").find(r1)?.groupValues?.get(1)?.replace("\\/", "/")
            val author1 = Regex("\"author_name\":\"(.*?)\"").find(r1)?.groupValues?.get(1) ?: ""
            val thumb1 = Regex("\"thumbnail_url\":\"(.*?)\"").find(r1)?.groupValues?.get(1)?.replace("\\/", "/")
            if (!title1.isNullOrBlank() && title1 != "null") {
                return AppResult.Success(VideoMetadata(title = title1, authorName = author1, thumbnailUrl = thumb1))
            }
            // Intento 2: scraping og:title del HTML
            val conn2 = java.net.URL(url).openConnection() as java.net.HttpURLConnection
            conn2.setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 10) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36")
            conn2.setRequestProperty("Accept-Language", "es-ES,es;q=0.9")
            conn2.connectTimeout = 12000
            conn2.readTimeout = 12000
            conn2.instanceFollowRedirects = true
            conn2.connect()
            val html = conn2.inputStream.bufferedReader().readText()
            android.util.Log.d("MetaDebug", "$platformName HTML: ${html.take(500)}")
            val ogTitle = Regex("<meta[^>]+property=[\"']og:title[\"'][^>]+content=[\"'](.*?)[\"']", RegexOption.IGNORE_CASE)
                .find(html)?.groupValues?.get(1)
                ?: Regex("<meta[^>]+content=[\"'](.*?)[\"'][^>]+property=[\"']og:title[\"']", RegexOption.IGNORE_CASE)
                    .find(html)?.groupValues?.get(1)
            val ogImage = Regex("<meta[^>]+property=[\"']og:image[\"'][^>]+content=[\"'](.*?)[\"']", RegexOption.IGNORE_CASE)
                .find(html)?.groupValues?.get(1)
            if (!ogTitle.isNullOrBlank()) {
                AppResult.Success(VideoMetadata(title = ogTitle, authorName = "", thumbnailUrl = ogImage))
            } else {
                AppResult.Error("$platformName no permite obtener el título automáticamente. Escríbelo manualmente.")
            }
        } catch (e: Exception) {
            android.util.Log.e("MetaDebug", "$platformName error: ${e.message}", e)
            AppResult.Error("$platformName no permite obtener el título automáticamente. Escríbelo manualmente.")
        }
    }
}
