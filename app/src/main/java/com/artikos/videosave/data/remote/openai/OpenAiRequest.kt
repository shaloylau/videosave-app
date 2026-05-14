package com.artikos.videosave.data.remote.openai

import com.google.gson.annotations.SerializedName

data class ChatCompletionRequest(
    val model: String = "gpt-4o-mini",
    val messages: List<ChatMessage>,
    @SerializedName("max_tokens") val maxTokens: Int = 300,
    val temperature: Double = 0.7
)

data class ChatMessage(
    val role: String,
    val content: String
)
