package me.camilanino.syntra.domain.usecase.notification

import me.camilanino.syntra.domain.repository.NotificationRepository
import javax.inject.Inject

/**
 * Caso de uso: marcar una notificacion como leida.
 */
class MarkNotificationAsReadUseCase @Inject constructor(
    private val notificationRepository: NotificationRepository
) {
    suspend operator fun invoke(notificationId: String): Result<Unit> {
        if (notificationId.isBlank()) {
            return Result.failure(IllegalArgumentException("El ID de la notificacion es obligatorio"))
        }
        return notificationRepository.markAsRead(notificationId)
    }
}
