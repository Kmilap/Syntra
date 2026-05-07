package me.camilanino.syntra.data.repository

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import me.camilanino.syntra.domain.model.Feedback
import me.camilanino.syntra.domain.repository.FeedbackRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementacion concreta de FeedbackRepository usando Firestore.
 *
 * Persiste el feedback en la coleccion "feedback" respetando exactamente
 * los campos que ya usa la pantalla legacy FeedbackPage.kt:
 *   - uid: ID del usuario que envia.
 *   - name: nombre desnormalizado.
 *   - message: contenido del feedback.
 *   - createdAt: timestamp del servidor.
 *
 * El campo `rating` del modelo de dominio se persiste solo si esta
 * presente, manteniendo compatibilidad con los documentos existentes
 * que no lo tienen.
 */
@Singleton
class FeedbackRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : FeedbackRepository {

    override suspend fun submitFeedback(feedback: Feedback): Result<Unit> {
        return try {
            val data = hashMapOf<String, Any>(
                "uid" to feedback.userId,
                "name" to feedback.userName,
                "message" to feedback.message,
                "createdAt" to FieldValue.serverTimestamp()
            )
            if (feedback.rating != null) {
                data["rating"] = feedback.rating
            }
            firestore.collection(FEEDBACK_COLLECTION).add(data).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        private const val FEEDBACK_COLLECTION = "feedback"
    }
}