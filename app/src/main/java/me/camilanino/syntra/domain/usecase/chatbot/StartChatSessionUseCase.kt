package me.camilanino.syntra.domain.usecase.chatbot

import me.camilanino.syntra.domain.repository.ChatbotRepository
import javax.inject.Inject

/**
 * Caso de uso: iniciar una nueva sesion de conversacion con el chatbot.
 *
 * Devuelve el ID de la sesion recien creada para que la UI lo
 * mantenga durante la conversacion.
 */
class StartChatSessionUseCase @Inject constructor(
    private val chatbotRepository: ChatbotRepository
) {
    operator fun invoke(): String = chatbotRepository.startNewSession()
}
