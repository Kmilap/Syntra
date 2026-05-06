package me.camilanino.syntra.domain.usecase.user

import me.camilanino.syntra.domain.model.User
import me.camilanino.syntra.domain.repository.UserRepository
import javax.inject.Inject

/**
 * Caso de uso: crear o actualizar el perfil de un usuario.
 *
 * Aplica validaciones basicas antes de persistir.
 */
class SaveUserProfileUseCase @Inject constructor(
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(user: User): Result<Unit> {
        if (user.id.isBlank()) {
            return Result.failure(IllegalArgumentException("El ID del usuario es obligatorio"))
        }
        if (user.fullName.isBlank()) {
            return Result.failure(IllegalArgumentException("El nombre completo es obligatorio"))
        }
        return userRepository.saveUserProfile(user)
    }
}
