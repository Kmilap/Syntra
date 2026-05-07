package me.camilanino.syntra.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import me.camilanino.syntra.data.local.NotificationStorage
import me.camilanino.syntra.data.mapper.buildNotificationFirestoreData
import me.camilanino.syntra.data.mapper.toNotification
import me.camilanino.syntra.data.remote.FcmHttpSender
import me.camilanino.syntra.data.remote.GenerateAccessToken
import me.camilanino.syntra.domain.model.Notification
import me.camilanino.syntra.domain.repository.NotificationRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementacion concreta de NotificationRepository.
 *
 * Orquesta tres componentes para el sistema de notificaciones:
 *  - Firestore: persiste el historial de notificaciones por usuario.
 *  - FcmHttpSender + GenerateAccessToken: envio real via FCM HTTP v1.
 *  - NotificationStorage: cache en memoria de notificaciones recibidas.
 *
 * Nota sobre el envio FCM:
 *   sendNotificationToUser persiste la notificacion en Firestore (el
 *   destinatario la podra leer en su historial). El envio real por FCM
 *   solo ocurre si se conoce el deviceToken del destinatario; eso queda
 *   pendiente hasta que la coleccion de tokens de dispositivo este
 *   integrada en una iteracion siguiente.
 */
@Singleton
class NotificationRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val fcmSender: FcmHttpSender,
    private val accessTokenGenerator: GenerateAccessToken,
    private val notificationStorage: NotificationStorage
) : NotificationRepository {

    override suspend fun sendNotificationToUser(
        userId: String,
        title: String,
        body: String,
        relatedReportId: String?
    ): Result<Unit> {
        return try {
            // 1. Persistir en Firestore (historial)
            val data = buildNotificationFirestoreData(
                recipientUserId = userId,
                title = title,
                body = body,
                relatedReportId = relatedReportId
            )
            firestore.collection(NOTIFICATIONS_COLLECTION).add(data).await()

            // 2. Cachear en memoria local (para UI inmediata)
            notificationStorage.addNotification(title, body)

            // 3. Intento de envio FCM real (best-effort)
            //    Solo se ejecuta si hay deviceToken; en este momento la
            //    coleccion de tokens de dispositivo no esta disponible,
            //    por lo que se omite. Cuando este integrada, se hara:
            //
            //    val accessToken = accessTokenGenerator.getAccessToken() ?: return ...
            //    val deviceToken = lookupDeviceTokenForUser(userId)
            //    fcmSender.sendNotification(accessToken, deviceToken, title, body)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun observeNotificationsByUser(userId: String): Flow<List<Notification>> = callbackFlow {
        val registration = firestore.collection(NOTIFICATIONS_COLLECTION)
            .whereEqualTo("recipientUserId", userId)
            .orderBy("sentAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val list = snapshot?.documents?.map { it.toNotification() } ?: emptyList()
                trySend(list)
            }
        awaitClose { registration.remove() }
    }

    override suspend fun markAsRead(notificationId: String): Result<Unit> {
        return try {
            firestore.collection(NOTIFICATIONS_COLLECTION).document(notificationId)
                .update("isRead", true)
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun observeUnreadCount(userId: String): Flow<Int> = callbackFlow {
        val registration = firestore.collection(NOTIFICATIONS_COLLECTION)
            .whereEqualTo("recipientUserId", userId)
            .whereEqualTo("isRead", false)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(0)
                    return@addSnapshotListener
                }
                trySend(snapshot?.size() ?: 0)
            }
        awaitClose { registration.remove() }
    }

    companion object {
        private const val NOTIFICATIONS_COLLECTION = "notifications"
    }
}