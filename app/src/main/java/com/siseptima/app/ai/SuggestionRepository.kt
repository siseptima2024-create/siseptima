package com.siseptima.app.ai

import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json

/**
 * Turns "what the interlocutor just said" + "who the user is" into short reply
 * suggestions, either as two spoken-reply candidates (main screen) or as a
 * row of quick-reply chips (keyboard).
 */
class SuggestionRepository(private val client: ClaudeClient) {

    private val json = Json { ignoreUnknownKeys = true; isLenient = true }

    suspend fun generateReplyOptions(
        heardText: String,
        userProfile: String
    ): ClaudeResult<List<ReplyOption>> {
        val system = buildString {
            append(
                "Sos el asistente de comunicación de Siseptima, una app para personas sordas o " +
                    "hipoacúsicas. El usuario no puede escuchar bien lo que le dicen; vos escuchás " +
                    "por él y le proponés qué responder en voz alta.\n\n"
            )
            if (userProfile.isNotBlank()) {
                append("Perfil e instrucciones del usuario:\n$userProfile\n\n")
            }
            append(
                "Te paso la frase que la otra persona le acaba de decir al usuario. Respondé con " +
                    "EXACTAMENTE dos opciones cortas de respuesta que el usuario podría decir en voz alta, " +
                    "en primera persona, en español. La primera opción debe tender más hacia una respuesta " +
                    "negativa/cautelosa y la segunda hacia una positiva/afirmativa (o la distinción más " +
                    "relevante posible según el contexto). Cada opción debe tener como máximo 20 palabras.\n\n" +
                    "Respondé ÚNICAMENTE con JSON válido, sin texto adicional ni bloques de código, con este " +
                    "formato exacto: {\"replies\":[{\"text\":\"...\",\"tone\":\"negative\"},{\"text\":\"...\",\"tone\":\"positive\"}]}"
            )
        }

        val userMessage = "Lo que dijo la otra persona: \"${heardText.trim()}\""

        return when (val result = client.send(system, userMessage)) {
            is ClaudeResult.Success -> parseReplyOptions(result.value)
            is ClaudeResult.Failure -> result
        }
    }

    suspend fun generateQuickChips(
        conversationContext: String,
        userProfile: String
    ): ClaudeResult<List<String>> {
        val system = buildString {
            append(
                "Sos el motor de sugerencias de un teclado de accesibilidad para personas sordas o " +
                    "hipoacúsicas llamado Siseptima. Proponés respuestas rápidas de una o pocas palabras " +
                    "para insertar en el campo de texto donde está escribiendo el usuario.\n\n"
            )
            if (userProfile.isNotBlank()) {
                append("Perfil e instrucciones del usuario:\n$userProfile\n\n")
            }
            append(
                "Respondé ÚNICAMENTE con JSON válido, sin texto adicional ni bloques de código, con este " +
                    "formato exacto: {\"chips\":[\"...\", \"...\", \"...\", \"...\"]}. " +
                    "Generá entre 4 y 6 chips cortos (máximo 4 palabras cada uno), en español, relevantes " +
                    "para responder a lo que se escuchó o escribió."
            )
        }

        val userMessage = if (conversationContext.isBlank()) {
            "Todavía no hay contexto; proponé saludos y respuestas genéricas de cortesía."
        } else {
            "Contexto reciente de la conversación: \"${conversationContext.trim()}\""
        }

        return when (val result = client.send(system, userMessage, maxTokens = 256)) {
            is ClaudeResult.Success -> parseQuickChips(result.value)
            is ClaudeResult.Failure -> result
        }
    }

    private fun parseReplyOptions(raw: String): ClaudeResult<List<ReplyOption>> {
        val payload = try {
            json.decodeFromString<ReplyOptionsPayload>(stripCodeFence(raw))
        } catch (e: Exception) {
            return ClaudeResult.Failure("No se pudo interpretar la respuesta de Claude.")
        }
        return if (payload.replies.isEmpty()) {
            ClaudeResult.Failure("Claude no devolvió sugerencias.")
        } else {
            ClaudeResult.Success(payload.replies.take(2))
        }
    }

    private fun parseQuickChips(raw: String): ClaudeResult<List<String>> {
        val payload = try {
            json.decodeFromString<QuickChipsPayload>(stripCodeFence(raw))
        } catch (e: Exception) {
            return ClaudeResult.Failure("No se pudo interpretar la respuesta de Claude.")
        }
        return if (payload.chips.isEmpty()) {
            ClaudeResult.Failure("Claude no devolvió chips.")
        } else {
            ClaudeResult.Success(payload.chips.take(6))
        }
    }

    private fun stripCodeFence(raw: String): String =
        raw.trim()
            .removePrefix("```json")
            .removePrefix("```")
            .removeSuffix("```")
            .trim()
}
