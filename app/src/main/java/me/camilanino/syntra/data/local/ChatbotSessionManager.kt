package me.camilanino.syntra.data.local

import javax.inject.Inject
import javax.inject.Singleton

/**
 * Manejo del historial de conversacion del chatbot por rol.
 *
 * Migrado desde ui/screens/ChatbotSessionManager.kt. Antes era un
 * `object` (singleton estatico, no inyectable). Ahora es una clase
 * @Singleton inyectable por Hilt.
 *
 * El historial se mantiene en memoria solamente; al cerrar la app
 * se pierde, lo cual coincide con el comportamiento original.
 */
@Singleton
class ChatbotSessionManager @Inject constructor() {

    private val conversations = mutableMapOf<String, MutableList<Pair<String, String>>>()

    /** Anade un nuevo mensaje al historial. */
    fun addMessage(role: String, sender: String, message: String) {
        val conversation = conversations.getOrPut(role) { mutableListOf() }
        conversation.add(sender to message)
        if (conversation.size > MAX_HISTORY_SIZE) {
            conversation.removeAt(0)
        }
    }

    /** Devuelve el historial de conversacion para un rol especifico. */
    fun getConversationHistory(role: String): List<Pair<String, String>> {
        return conversations[role]?.toList() ?: emptyList()
    }

    /** Limpia el historial de un rol. */
    fun clearHistory(role: String) {
        conversations.remove(role)
    }

    companion object {
        private const val MAX_HISTORY_SIZE = 10
    }
}