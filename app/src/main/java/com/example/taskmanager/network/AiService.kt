package com.example.taskmanager.network

import retrofit2.http.Body
import retrofit2.http.POST

data class AiMessage(
    val role: String,
    val content: String
)

data class AiRequest(
    val model: String = "meta-llama/llama-3.2-3b-instruct:free",
    val messages: List<AiMessage>,
    val max_tokens: Int = 500,
    val temperature: Double = 0.7
)

data class AiChoiceMessage(
    val content: String?
)

data class AiChoice(
    val message: AiChoiceMessage?
)

data class AiResponse(
    val choices: List<AiChoice>
)

interface AiService {
    @POST("chat/completions")
    suspend fun generate(@Body request: AiRequest): AiResponse
}

