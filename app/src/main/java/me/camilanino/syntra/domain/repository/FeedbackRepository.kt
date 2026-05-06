package me.camilanino.syntra.domain.repository

import me.camilanino.syntra.domain.model.Feedback

/**
 * Contrato del repositorio de retroalimentacion (feedback).
 *
 * Maneja el envio de comentarios y calificaciones del usuario sobre
 * la app o reportes especificos.
 */
interface FeedbackRepository {

    /** Envia un nuevo feedback al backend. */
    suspend fun submitFeedback(feedback: Feedback): Result<Unit>
}
