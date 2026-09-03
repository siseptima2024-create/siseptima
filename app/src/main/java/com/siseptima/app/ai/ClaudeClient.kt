package com.siseptima.app.ai

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

sealed class ClaudeResult<out T> {
    data class Success<T>(val value: T) : ClaudeResult<T>()
    data class Failure(val message: String) : ClaudeResult<Nothing>()
}

/**
 * Thin wrapper over the Anthropic Messages API (https://api.anthropic.com/v1/messages).
 * The API key never leaves the device except as the x-api-key header on this call.
 */
class ClaudeClient(private val apiKey: String, private val model: String = DEFAULT_MODEL) {

    private val json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    }

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(15, TimeUnit.SECONDS)
        .build()

    suspend fun send(systemPrompt: String, userMessage: String, maxTokens: Int = 512): ClaudeResult<String> =
        withContext(Dispatchers.IO) {
            if (apiKey.isBlank()) {
                return@withContext ClaudeResult.Failure("Falta configurar la clave de API en Ajustes.")
            }

            val requestBody = AnthropicRequest(
                model = model,
                maxTokens = maxTokens,
                system = systemPrompt,
                messages = listOf(AnthropicMessage(role = "user", content = userMessage))
            )

            val body = json.encodeToString(requestBody).toRequestBody(JSON_MEDIA_TYPE)

            val request = Request.Builder()
                .url(ENDPOINT)
                .addHeader("x-api-key", apiKey)
                .addHeader("anthropic-version", ANTHROPIC_VERSION)
                .addHeader("content-type", "application/json")
                .post(body)
                .build()

            try {
                httpClient.newCall(request).execute().use { response ->
                    val rawBody = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        val message = runCatching { json.decodeFromString<AnthropicErrorResponse>(rawBody) }
                            .getOrNull()?.error?.message ?: "Error HTTP ${response.code}"
                        return@withContext ClaudeResult.Failure(message)
                    }
                    val parsed = json.decodeFromString<AnthropicResponse>(rawBody)
                    val text = parsed.content.firstOrNull { it.type == "text" }?.text
                    if (text.isNullOrBlank()) {
                        ClaudeResult.Failure("Respuesta vacía de Claude.")
                    } else {
                        ClaudeResult.Success(text)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: IOException) {
                ClaudeResult.Failure(e.message ?: "Error de red al contactar a Claude.")
            } catch (e: Exception) {
                ClaudeResult.Failure("Respuesta inesperada de Claude.")
            }
        }

    companion object {
        private const val ENDPOINT = "https://api.anthropic.com/v1/messages"
        private const val ANTHROPIC_VERSION = "2023-06-01"
        const val DEFAULT_MODEL = "claude-sonnet-5"
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    }
}
