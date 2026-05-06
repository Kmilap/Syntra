package me.camilanino.syntra.domain.usecase.notification

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import me.camilanino.syntra.domain.repository.AuthRepository
import me.camilanino.syntra.domain.repository.NotificationRepository
import javax.inject.Inject

/**
 * Caso de uso: observar el conteo de notificaciones no leidas.
 *
 * Util para mostrar el badge rojo en el icono de notificaciones.
 */
class ObserveUnreadCountUseCase @Inject constructor(
    private val notificationRepository: NotificationRepository,
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Flow<Int> {
        val userId = authRepository.getCurrentUserId() ?: return flowOf(0)
        return notificationRepository.observeUnreadCount(userId)
    }
}
