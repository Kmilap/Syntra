package me.camilanino.syntra.domain.model

/**
 * Retroalimentacion enviada por un usuario sobre la app o un reporte.
 *
 * @property id Identificador unico (asignado por el backend).
 * @property userId UID del usuario que envia el feedback.
 * @property userName Nombre desnormalizado del usuario (denormalizado para listados).
 * @property message Contenido del feedback.
 * @property rating Calificacion numerica (1 a 5, opcional).
 * @property submittedAt Timestamp de envio (epoch millis).
 */
data class Feedback(
    val id: String,
    val userId: String,
    val userName: String = "Usuario",
    val message: String,
    val rating: Int? = null,
    val submittedAt: Long = System.currentTimeMillis()
) {
    val isValid: Boolean get() = message.isNotBlank() && (rating == null || rating in 1..5)
}