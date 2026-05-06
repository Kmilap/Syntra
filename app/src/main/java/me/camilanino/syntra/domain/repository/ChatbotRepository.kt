package me.camilanino.syntra.domain.repository

import me.camilanino.syntra.domain.model.ChatMessage

/**
 * Contrato del repositorio del chatbot conversacional.
 *
 * Abstrae la interaccion con el motor de IA (OpenAI u otro) sin
 * acoplar el dominio a un proveedor especifico.
 */
interface ChatbotRepository {

    /**
     * Envia un mensaje del usuario al chatbot y obtiene su respuesta.
     *
     * @param sessionId ID de la sesion de conversacion (mantiene contexto).
     * @param userMessage Mensaje del usuario.
     * @return Respuesta del chatbot como ChatMessage.
     */
    suspend fun sendMessage(sessionId: String, userMessage: String): Result<ChatMessage>

    /** Inicia una nueva sesion de conversacion. Devuelve el ID. */
    fun startNewSession(): String
}
