package me.camilanino.syntra.domain.model

/**
 * Notificación push enviada o recibida en Syntra.
 *
 * @property id Identificador único de la notificación.
 * @property recipientUserId ID del usuario destinatario.
 * @property title Título mostrado en la notificación.
 * @property body Cuerpo del mensaje.
 * @property relatedReportId ID del reporte asociado (opcional).
 * @property isRead Si el usuario ya leyó la notificación.
 * @property sentAt Timestamp de envío (epoch millis).
 */
data class Notification(
    val id: String,
    val recipientUserId: String,
    val title: String,
    val body: String,
    val relatedReportId: String? = null,
    val isRead: Boolean = false,
    val sentAt: Long = System.currentTimeMillis()
)
