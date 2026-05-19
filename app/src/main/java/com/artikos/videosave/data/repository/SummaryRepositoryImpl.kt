package com.artikos.videosave.data.repository

import com.artikos.videosave.BuildConfig
import com.artikos.videosave.core.util.AppResult
import com.artikos.videosave.data.remote.gemini.GeminiApi
import com.artikos.videosave.data.remote.gemini.GeminiContent
import com.artikos.videosave.data.remote.gemini.GeminiPart
import com.artikos.videosave.data.remote.gemini.GeminiRequest
import com.artikos.videosave.data.remote.gemini.GeminiSystemInstruction
import com.artikos.videosave.domain.model.VideoAnalysis
import com.artikos.videosave.domain.model.VideoPlatform
import com.artikos.videosave.domain.model.VideoType
import com.artikos.videosave.domain.repository.SummaryRepository
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SummaryRepositoryImpl @Inject constructor(
    private val geminiApi: GeminiApi,
    private val gson: Gson
) : SummaryRepository {

    override suspend fun analyzeVideo(
        title: String,
        platform: VideoPlatform,
        userNote: String,
        hintVideoType: VideoType?
    ): AppResult<VideoAnalysis> {
        return try {
            val categories = VideoType.entries.joinToString(", ") { it.name }

            val systemPrompt = """
                Eres un asistente que analiza videos guardados.
                Responde SIEMPRE con JSON válido, sin markdown, sin explicaciones extra.
                Responde en español.
            """.trimIndent()

            val userPrompt = if (hintVideoType != null) {
                // User chose a category — only generate the summary
                buildString {
                    appendLine("Genera un resumen personalizado de 3 oraciones sobre este video:")
                    appendLine("- Plataforma: ${platform.displayName}")
                    appendLine("- Título: $title")
                    if (userNote.isNotBlank()) appendLine("- Nota del usuario: $userNote")
                    appendLine("- Categoría: ${hintVideoType.displayName}")
                    appendLine()
                    append("""Responde ÚNICAMENTE con este JSON:
{"category":"${hintVideoType.name}","summary":"<resumen de 3 oraciones en español>"}""")
                }
            } else {
                // Auto-detect — Gemini chooses category AND writes summary
                buildString {
                    appendLine("Analiza este video, detecta su categoría y genera un resumen:")
                    appendLine("- Plataforma: ${platform.displayName}")
                    appendLine("- Título: $title")
                    if (userNote.isNotBlank()) appendLine("- Nota del usuario: $userNote")
                    appendLine()
                    appendLine("Categorías disponibles (elige UNA): $categories")
                    appendLine()
                    append("""Responde ÚNICAMENTE con este JSON:
{"category":"<CATEGORIA_EXACTA>","summary":"<resumen de 3 oraciones en español>"}""")
                }
            }

            val response = geminiApi.generateContent(
                apiKey = BuildConfig.GEMINI_API_KEY,
                request = GeminiRequest(
                    contents = listOf(
                        GeminiContent(role = "user", parts = listOf(GeminiPart(userPrompt)))
                    ),
                    systemInstruction = GeminiSystemInstruction(
                        parts = listOf(GeminiPart(systemPrompt))
                    )
                )
            )

            val rawText = response.candidates.firstOrNull()
                ?.content?.parts?.firstOrNull()?.text?.trim()
                ?: return AppResult.Error("Respuesta vacía de la IA")

            val json = rawText.cleanJsonResponse()
            val parsed = gson.fromJson(json, VideoAnalysisResponse::class.java)

            AppResult.Success(
                VideoAnalysis(
                    videoType = VideoType.fromName(parsed.category),
                    summary = parsed.summary.ifBlank { "Resumen no disponible." }
                )
            )
        } catch (e: Exception) {
            AppResult.Error("Error al analizar video con IA: ${e.localizedMessage}", e)
        }
    }

    // ── Internal DTO for Gson ──────────────────────────────────────────────

    private data class VideoAnalysisResponse(
        @SerializedName("category") val category: String = "OTRO",
        @SerializedName("summary") val summary: String = ""
    )
}

// ── Extension: strip markdown wrappers Gemini sometimes adds ──────────────

private fun String.cleanJsonResponse(): String =
    this.removePrefix("```json")
        .removePrefix("```")
        .removeSuffix("```")
        .trim()
