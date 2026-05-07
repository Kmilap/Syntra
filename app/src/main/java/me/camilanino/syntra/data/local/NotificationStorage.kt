package me.camilanino.syntra.data.local

import androidx.compose.runtime.mutableStateListOf
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Almacenamiento en memoria de notificaciones recibidas en la sesion actual.
 *
 * Migrado desde ui/screens/NotificationStorage.kt. Antes era un object;
 * ahora es una clase @Singleton inyectable. Mantiene exactamente el
 * mismo comportamiento (memoria volatil, se pierde al cerrar la app).
 */
@Singleton
class NotificationStorage @Inject constructor() {

    private val notifications = mutableStateListOf<NotificationData>()

    fun addNotification(title: String, message: String) {
        val timestamp = java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss")
            .format(java.util.Date())
        notifications.add(NotificationData(title, message, timestamp))
    }

    fun getAllNotifications(): List<NotificationData> = notifications.toList()

    fun clearAll() {
        notifications.clear()
    }
}

/** Modelo simple de notificacion en memoria local. */
data class NotificationData(
    val title: String,
    val message: String,
    val timestamp: String
)