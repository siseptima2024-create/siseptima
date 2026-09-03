package com.siseptima.app.ai

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// --- Anthropic Messages API wire format -----------------------------------

@Serializable
data class AnthropicRequest(
    val model: String,
    @SerialName("max_tokens") val maxTokens: Int,
    val system: String,
    val messages: List<AnthropicMessage>,
    val temperature: Double = 0.6
)

@Serializable
data class AnthropicMessage(
    val role: String,
    val content: String
)

@Serializable
data class AnthropicResponse(
    val id: String? = null,
    val content: List<AnthropicContentBlock> = emptyList(),
    @SerialName("stop_reason") val stopReason: String? = null
)

@Serializable
data class AnthropicContentBlock(
    val type: String,
    val text: String? = null
)

@Serializable
data class AnthropicErrorResponse(
    val type: String? = null,
    val error: AnthropicErrorBody? = null
)

@Serializable
data class AnthropicErrorBody(
    val type: String? = null,
    val message: String? = null
)

// --- App-level domain models -----------------------------------------------

@Serializable
data class ReplyOption(
    val text: String,
    val tone: String = "neutral"
)

@Serializable
data class ReplyOptionsPayload(
    val replies: List<ReplyOption>
)

@Serializable
data class QuickChipsPayload(
    val chips: List<String>
)
