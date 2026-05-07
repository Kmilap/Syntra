package me.camilanino.syntra.data.repository

import me.camilanino.syntra.data.local.ChatbotSessionManager
import me.camilanino.syntra.data.mapper.buildBotChatMessage
import me.camilanino.syntra.data.remote.ApiKeyProvider
import me.camilanino.syntra.data.remote.SyntraOpenAIClient
import me.camilanino.syntra.domain.model.ChatMessage
import me.camilanino.syntra.domain.repository.ChatbotRepository
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementacion concreta de ChatbotRepository.
 *
 * Orquesta los componentes de la capa de datos para el chatbot:
 *  - ApiKeyProvider: obtiene la API key de OpenAI.
 *  - SyntraOpenAIClient: hace la llamada HTTP y maneja el prompt.
 *  - ChatbotSessionManager: mantiene el historial de la conversacion.
 *
 * Nota: Esta implementacion devuelve ChatMessage del dominio (puro,
 * sin botones ni rutas de Compose). La logica de presentacion con
 * emojis, botones y respuestas locales del legacy ChatbotBrain
 * permanece en la capa de UI hasta que esta sea migrada en una
 * iteracion siguiente.
 *
 * Por defecto, sendMessage usa el rol "usuario". El sessionId se
 * mapea internamente a "usuario" o "agente" segun el contexto.
 */
@Singleton
class ChatbotRepositoryImpl @Inject constructor(
    private val openAIClient: SyntraOpenAIClient,
    private val apiKeyProvider: ApiKeyProvider,
    private val sessionManager: ChatbotSessionManager
) : ChatbotRepository {

    override suspend fun sendMessage(
        sessionId: String,
        userMessage: String
    ): Result<ChatMessage> {
        return try {
            val apiKey = apiKeyProvider.getOpenAIKey()
                ?: return Result.failure(IllegalStateException("API key de OpenAI no disponible"))

            // El sessionId se usa como key del historial. Si es un rol conocido
            // (usuario/agente), se usa directo; si no, default a "usuario".
            val role = when (sessionId.lowercase()) {
                "agente" -> "agente"
                else -> "usuario"
            }

            val responseText = openAIClient.getResponse(apiKey, userMessage, role)

            Result.success(buildBotChatMessage(sessionId, responseText))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun startNewSession(): String {
        return UUID.randomUUID().toString()
    }
}