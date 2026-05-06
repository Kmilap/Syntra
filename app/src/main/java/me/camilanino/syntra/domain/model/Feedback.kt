package me.camilanino.syntra.domain.model

/**
 * Retroalimentación enviada por un usuario sobre la app o un reporte.
 *
 * @property id Identificador único.
 * @property userId ID del usuario que envía el feedback.
 * @property message Contenido del feedback.
 * @property rating Calificación numérica (1 a 5, opcional).
 * @property submittedAt Timestamp de envío (epoch millis).
 */
data class Feedback(
    val id: String,
    val userId: String,
    val message: String,
    val rating: Int? = null,
    val submittedAt: Long = System.currentTimeMillis()
) {
    val isValid: Boolean get() = message.isNotBlank() && (rating == null || rating in 1..5)
}
