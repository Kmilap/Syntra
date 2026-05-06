package me.camilanino.syntra.domain.usecase.notification

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import me.camilanino.syntra.domain.model.Notification
import me.camilanino.syntra.domain.repository.AuthRepository
import me.camilanino.syntra.domain.repository.NotificationRepository
import javax.inject.Inject

/**
 * Caso de uso: observar el historial de notificaciones del usuario actual.
 *
 * Si no hay sesion activa, devuelve un flow vacio.
 */
class ObserveUserNotificationsUseCase @Inject constructor(
    private val notificationRepository: NotificationRepository,
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Flow<List<Notification>> {
        val userId = authRepository.getCurrentUserId() ?: return flowOf(emptyList())
        return notificationRepository.observeNotificationsByUser(userId)
    }
}
