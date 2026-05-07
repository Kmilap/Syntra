package me.camilanino.syntra.data.mapper

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import me.camilanino.syntra.domain.model.Notification

/**
 * Mappers entre Firestore y el modelo de dominio Notification.
 */

fun DocumentSnapshot.toNotification(): Notification {
    val data = data ?: emptyMap<String, Any?>()
    return Notification(
        id = id,
        recipientUserId = data["recipientUserId"] as? String ?: "",
        title = data["title"] as? String ?: "",
        body = data["body"] as? String ?: "",
        relatedReportId = data["relatedReportId"] as? String,
        isRead = data["isRead"] as? Boolean ?: false,
        sentAt = (data["sentAt"] as? Timestamp)?.toDate()?.time
            ?: System.currentTimeMillis()
    )
}

/**
 * Construye el mapa para persistir una notificacion en Firestore.
 */
fun buildNotificationFirestoreData(
    recipientUserId: String,
    title: String,
    body: String,
    relatedReportId: String?
): HashMap<String, Any> {
    val data = hashMapOf<String, Any>(
        "recipientUserId" to recipientUserId,
        "title" to title,
        "body" to body,
        "isRead" to false,
        "sentAt" to FieldValue.serverTimestamp()
    )
    if (relatedReportId != null) {
        data["relatedReportId"] = relatedReportId
    }
    return data
}