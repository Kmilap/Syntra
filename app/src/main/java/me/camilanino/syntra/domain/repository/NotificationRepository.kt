package me.camilanino.syntra.domain.repository

import kotlinx.coroutines.flow.Flow
import me.camilanino.syntra.domain.model.Notification

/**
 * Contrato del repositorio de notificaciones push.
 *
 * Maneja tanto el envio de notificaciones (FCM) como el historial
 * persistente de notificaciones de cada usuario.
 */
interface NotificationRepository {

    /** Envia una notificacion push a un usuario especifico. */
    suspend fun sendNotificationToUser(
        userId: String,
        title: String,
        body: String,
        relatedReportId: String? = null
    ): Result<Unit>

    /** Observa el historial de notificaciones de un usuario. */
    fun observeNotificationsByUser(userId: String): Flow<List<Notification>>

    /** Marca una notificacion como leida. */
    suspend fun markAsRead(notificationId: String): Result<Unit>

    /** Cuenta las notificaciones no leidas de un usuario. */
    fun observeUnreadCount(userId: String): Flow<Int>
}
