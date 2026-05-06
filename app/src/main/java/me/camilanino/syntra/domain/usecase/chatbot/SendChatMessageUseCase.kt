package me.camilanino.syntra.domain.usecase.chatbot

import me.camilanino.syntra.domain.model.ChatMessage
import me.camilanino.syntra.domain.repository.ChatbotRepository
import javax.inject.Inject

/**
 * Caso de uso: enviar un mensaje al chatbot y recibir su respuesta.
 *
 * Valida el mensaje del usuario antes de delegar al repositorio.
 */
class SendChatMessageUseCase @Inject constructor(
    private val chatbotRepository: ChatbotRepository
) {
    suspend operator fun invoke(
        sessionId: String,
        userMessage: String
    ): Result<ChatMessage> {
        if (sessionId.isBlank()) {
            return Result.failure(IllegalArgumentException("La sesion es obligatoria"))
        }
        if (userMessage.isBlank()) {
            return Result.failure(IllegalArgumentException("El mensaje no puede estar vacio"))
        }
        if (userMessage.length > MAX_MESSAGE_LENGTH) {
            return Result.failure(IllegalArgumentException("El mensaje supera los $MAX_MESSAGE_LENGTH caracteres"))
        }
        return chatbotRepository.sendMessage(sessionId, userMessage.trim())
    }

    companion object {
        private const val MAX_MESSAGE_LENGTH = 1000
    }
}
