package me.camilanino.syntra.data.mapper

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import me.camilanino.syntra.domain.model.User
import me.camilanino.syntra.domain.model.UserRole

/**
 * Mappers entre Firestore y el modelo de dominio User.
 */

fun DocumentSnapshot.toUser(): User {
    val data = data ?: emptyMap<String, Any?>()
    return User(
        id = id,
        email = data["email"] as? String ?: "",
        fullName = data["fullName"] as? String ?: data["name"] as? String ?: "",
        phone = data["phone"] as? String,
        role = UserRole.fromString(data["role"] as? String),
        profileImageUrl = data["profileImageUrl"] as? String ?: data["photoUrl"] as? String,
        createdAt = (data["createdAt"] as? Timestamp)?.toDate()?.time
            ?: System.currentTimeMillis()
    )
}

/**
 * Construye el mapa para persistir un User en Firestore.
 */
fun User.toFirestoreMap(): Map<String, Any?> = mapOf(
    "email" to email,
    "fullName" to fullName,
    "phone" to phone,
    "role" to role.name.lowercase(),
    "profileImageUrl" to profileImageUrl,
    "createdAt" to Timestamp(java.util.Date(createdAt))
)