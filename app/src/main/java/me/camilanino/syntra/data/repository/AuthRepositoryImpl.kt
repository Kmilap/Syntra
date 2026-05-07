package me.camilanino.syntra.data.repository

import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import me.camilanino.syntra.data.mapper.toUser
import me.camilanino.syntra.domain.model.User
import me.camilanino.syntra.domain.model.UserRole
import me.camilanino.syntra.domain.repository.AuthRepository
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementacion concreta de AuthRepository usando Firebase Auth + Firestore.
 *
 * Esta clase es la unica que conoce Firebase Auth en el proyecto. El resto
 * del codigo (UseCases, ViewModels, UI) habla solo con la interfaz
 * AuthRepository, lo cual permite cambiar Firebase por otro backend sin
 * modificar el dominio.
 */
@Singleton
class AuthRepositoryImpl @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : AuthRepository {

    override suspend fun login(email: String, password: String): Result<User> {
        return try {
            val authResult = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val uid = authResult.user?.uid
                ?: return Result.failure(IllegalStateException("Login sin UID"))

            val userDoc = firestore.collection(USERS_COLLECTION).document(uid).get().await()
            if (!userDoc.exists()) {
                return Result.failure(IllegalStateException("Perfil de usuario no existe en Firestore"))
            }
            Result.success(userDoc.toUser())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun register(
        email: String,
        password: String,
        fullName: String,
        phone: String?,
        role: UserRole
    ): Result<User> {
        return try {
            val authResult = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val uid = authResult.user?.uid
                ?: return Result.failure(IllegalStateException("Registro sin UID"))

            val now = System.currentTimeMillis()
            val profileData = mapOf(
                "email" to email,
                "fullName" to fullName,
                "phone" to phone,
                "role" to role.name.lowercase(),
                "profileImageUrl" to null,
                "createdAt" to Timestamp(java.util.Date(now))
            )
            firestore.collection(USERS_COLLECTION).document(uid).set(profileData).await()

            Result.success(
                User(
                    id = uid,
                    email = email,
                    fullName = fullName,
                    phone = phone,
                    role = role,
                    profileImageUrl = null,
                    createdAt = now
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout(): Result<Unit> = try {
        firebaseAuth.signOut()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun sendPasswordReset(email: String): Result<Unit> = try {
        firebaseAuth.sendPasswordResetEmail(email).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override fun observeCurrentUser(): Flow<User?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            val uid = auth.currentUser?.uid
            if (uid == null) {
                trySend(null)
            } else {
                firestore.collection(USERS_COLLECTION).document(uid)
                    .get()
                    .addOnSuccessListener { doc ->
                        trySend(if (doc.exists()) doc.toUser() else null)
                    }
                    .addOnFailureListener { trySend(null) }
            }
        }
        firebaseAuth.addAuthStateListener(listener)
        awaitClose { firebaseAuth.removeAuthStateListener(listener) }
    }

    override fun getCurrentUserId(): String? = firebaseAuth.currentUser?.uid

    companion object {
        private const val USERS_COLLECTION = "users"
    }
}