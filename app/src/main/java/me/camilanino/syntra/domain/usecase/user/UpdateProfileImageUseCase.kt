package me.camilanino.syntra.domain.usecase.user

import me.camilanino.syntra.domain.repository.AuthRepository
import me.camilanino.syntra.domain.repository.StorageRepository
import me.camilanino.syntra.domain.repository.UserRepository
import javax.inject.Inject

/**
 * Caso de uso: actualizar la foto de perfil del usuario actual.
 *
 * Orquesta dos repositorios:
 *  1. Sube la imagen al StorageRepository.
 *  2. Actualiza la URL de la foto en UserRepository.
 */
class UpdateProfileImageUseCase @Inject constructor(
    private val userRepository: UserRepository,
    private val storageRepository: StorageRepository,
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(localImageUri: String): Result<String> {
        if (localImageUri.isBlank()) {
            return Result.failure(IllegalArgumentException("La URI de la imagen es obligatoria"))
        }

        val userId = authRepository.getCurrentUserId()
            ?: return Result.failure(IllegalStateException("No hay usuario autenticado"))

        val remotePath = "profiles/$userId.jpg"
        val imageUrl = storageRepository.uploadImage(localImageUri, remotePath).getOrElse {
            return Result.failure(it)
        }

        return userRepository.updateProfileImage(userId, imageUrl).map { imageUrl }
    }
}
