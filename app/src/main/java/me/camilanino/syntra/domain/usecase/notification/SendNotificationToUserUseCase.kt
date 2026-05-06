package me.camilanino.syntra.domain.usecase.notification

import me.camilanino.syntra.domain.repository.NotificationRepository
import javax.inject.Inject

/**
 * Caso de uso: enviar una notificacion push a un usuario especifico.
 *
 * Tipicamente usado por el agente de transito para notificar
 * al ciudadano sobre cambios de estado de su reporte.
 */
class SendNotificationToUserUseCase @Inject constructor(
    private val notificationRepository: NotificationRepository
) {
    suspend operator fun invoke(
        userId: String,
        title: String,
        body: String,
        relatedReportId: String? = null
    ): Result<Unit> {
        if (userId.isBlank()) {
            return Result.failure(IllegalArgumentException("El ID del usuario es obligatorio"))
        }
        if (title.isBlank() || body.isBlank()) {
            return Result.failure(IllegalArgumentException("Titulo y cuerpo son obligatorios"))
        }
        return notificationRepository.sendNotificationToUser(
            userId = userId,
            title = title,
            body = body,
            relatedReportId = relatedReportId
        )
    }
}
