package com.artikos.videosave.data.repository

import com.artikos.videosave.BuildConfig
import com.artikos.videosave.core.util.AppResult
import com.artikos.videosave.data.remote.openai.ChatCompletionRequest
import com.artikos.videosave.data.remote.openai.ChatMessage
import com.artikos.videosave.data.remote.openai.OpenAiApi
import com.artikos.videosave.domain.model.VideoPlatform
import com.artikos.videosave.domain.repository.SummaryRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SummaryRepositoryImpl @Inject constructor(
    private val openAiApi: OpenAiApi
) : SummaryRepository {

    override suspend fun generateSummary(
        title: String,
        platform: VideoPlatform,
        userNote: String
    ): AppResult<String> {
        return try {
            val systemPrompt = "Eres un asistente que ayuda a recordar videos guardados. " +
                "Responde siempre en español. Sé conciso y preciso."

            val userPrompt = buildString {
                appendLine("Crea un resumen de exactamente 3 oraciones sobre este video guardado:")
                appendLine("- Plataforma: ${platform.displayName}")
                appendLine("- Título: $title")
                if (userNote.isNotBlank()) {
                    appendLine("- Nota del usuario: $userNote")
                }
                appendLine()
                append("El resumen debe describir de qué trata el video y por qué el usuario lo guardó.")
            }

            val response = openAiApi.generateCompletion(
                bearerToken = "Bearer ${BuildConfig.OPENAI_API_KEY}",
                request = ChatCompletionRequest(
                    messages = listOf(
                        ChatMessage("system", systemPrompt),
                        ChatMessage("user", userPrompt)
                    )
                )
            )

            val summary = response.choices.firstOrNull()?.message?.content?.trim()
                ?: "Resumen no disponible."
            AppResult.Success(summary)
        } catch (e: Exception) {
            AppResult.Error("Error al generar resumen: ${e.localizedMessage}", e)
        }
    }
}
