package me.camilanino.syntra.data.mapper

import me.camilanino.syntra.domain.model.ChatAuthor
import me.camilanino.syntra.domain.model.ChatMessage
import java.util.UUID

/**
 * Helper para construir un ChatMessage del bot a partir de la respuesta
 * de un servicio de IA externo (OpenAI u otro).
 */
fun buildBotChatMessage(sessionId: String, content: String): ChatMessage = ChatMessage(
    id = UUID.randomUUID().toString(),
    sessionId = sessionId,
    content = content,
    author = ChatAuthor.BOT,
    timestamp = System.currentTimeMillis()
)

/**
 * Helper para construir un ChatMessage del usuario.
 */
fun buildUserChatMessage(sessionId: String, content: String): ChatMessage = ChatMessage(
    id = UUID.randomUUID().toString(),
    sessionId = sessionId,
    content = content,
    author = ChatAuthor.USER,
    timestamp = System.currentTimeMillis()
)