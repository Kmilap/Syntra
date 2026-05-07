package me.camilanino.syntra.data.repository

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import me.camilanino.syntra.data.mapper.toFirestoreMap
import me.camilanino.syntra.data.mapper.toUser
import me.camilanino.syntra.domain.model.User
import me.camilanino.syntra.domain.repository.UserRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementacion concreta de UserRepository usando Firestore.
 *
 * Maneja la informacion de perfil (nombre, telefono, foto, rol) en la
 * coleccion "users" de Firestore.
 *
 * @property firestore instancia de Firestore inyectada por Hilt.
 */
@Singleton
class UserRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore
) : UserRepository {

    override suspend fun getUserById(userId: String): Result<User> = try {
        val doc = firestore.collection(USERS_COLLECTION).document(userId).get().await()
        if (!doc.exists()) {
            Result.failure(NoSuchElementException("Usuario $userId no encontrado"))
        } else {
            Result.success(doc.toUser())
        }
    } catch (e: Exception) {
        Result.failure(e)
    }

    override fun observeUserById(userId: String): Flow<User?> = callbackFlow {
        val registration = firestore.collection(USERS_COLLECTION).document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(null)
                    return@addSnapshotListener
                }
                trySend(if (snapshot != null && snapshot.exists()) snapshot.toUser() else null)
            }
        awaitClose { registration.remove() }
    }

    override suspend fun saveUserProfile(user: User): Result<Unit> = try {
        firestore.collection(USERS_COLLECTION).document(user.id)
            .set(user.toFirestoreMap())
            .await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun updateProfileImage(userId: String, imageUrl: String): Result<Unit> = try {
        firestore.collection(USERS_COLLECTION).document(userId)
            .update("profileImageUrl", imageUrl)
            .await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    companion object {
        private const val USERS_COLLECTION = "users"
    }
}