package me.camilanino.syntra.domain.repository

import kotlinx.coroutines.flow.Flow
import me.camilanino.syntra.domain.model.User

/**
 * Contrato del repositorio de perfiles de usuario.
 *
 * Maneja la informacion del perfil (nombre, telefono, foto, etc.),
 * separada de las operaciones de autenticacion.
 */
interface UserRepository {

    /** Obtiene el perfil completo de un usuario por su ID. */
    suspend fun getUserById(userId: String): Result<User>

    /** Observa el perfil de un usuario (emite cada vez que cambia). */
    fun observeUserById(userId: String): Flow<User?>

    /** Crea o actualiza el perfil del usuario. */
    suspend fun saveUserProfile(user: User): Result<Unit>

    /** Actualiza la URL de la foto de perfil. */
    suspend fun updateProfileImage(userId: String, imageUrl: String): Result<Unit>
}
