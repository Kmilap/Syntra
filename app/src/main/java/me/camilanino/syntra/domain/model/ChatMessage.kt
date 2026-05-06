package me.camilanino.syntra.domain.model

/**
 * Mensaje del chatbot conversacional de Syntra.
 *
 * @property id Identificador único del mensaje.
 * @property sessionId ID de la sesión de chat.
 * @property content Texto del mensaje.
 * @property author Quién envió el mensaje (USER o BOT).
 * @property timestamp Timestamp del mensaje (epoch millis).
 */
data class ChatMessage(
    val id: String,
    val sessionId: String,
    val content: String,
    val author: ChatAuthor,
    val timestamp: Long = System.currentTimeMillis()
)

/** Origen del mensaje en una conversación. */
enum class ChatAuthor { USER, BOT }
