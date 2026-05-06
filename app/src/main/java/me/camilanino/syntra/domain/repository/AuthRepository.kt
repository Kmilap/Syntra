package me.camilanino.syntra.domain.repository

import kotlinx.coroutines.flow.Flow
import me.camilanino.syntra.domain.model.User
import me.camilanino.syntra.domain.model.UserRole

/**
 * Contrato del repositorio de autenticacion.
 *
 * Define las operaciones de autenticacion de usuarios sin acoplar
 * el dominio a Firebase Auth ni a ninguna otra implementacion.
 *
 * La implementacion concreta vive en data/repository/AuthRepositoryImpl.kt.
 */
interface AuthRepository {

    /** Inicia sesion con email y contrasena. */
    suspend fun login(email: String, password: String): Result<User>

    /** Registra un nuevo usuario con su rol. */
    suspend fun register(
        email: String,
        password: String,
        fullName: String,
        phone: String?,
        role: UserRole
    ): Result<User>

    /** Cierra la sesion actual. */
    suspend fun logout(): Result<Unit>

    /** Envia un correo de restablecimiento de contrasena. */
    suspend fun sendPasswordReset(email: String): Result<Unit>

    /** Observa el usuario autenticado actualmente (null si no hay sesion). */
    fun observeCurrentUser(): Flow<User?>

    /** Obtiene el ID del usuario actual de forma sincrona. Null si no hay sesion. */
    fun getCurrentUserId(): String?
}
