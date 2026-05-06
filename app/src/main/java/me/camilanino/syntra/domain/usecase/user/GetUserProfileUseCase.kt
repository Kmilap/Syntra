package me.camilanino.syntra.domain.usecase.user

import me.camilanino.syntra.domain.model.User
import me.camilanino.syntra.domain.repository.AuthRepository
import me.camilanino.syntra.domain.repository.UserRepository
import javax.inject.Inject

/**
 * Caso de uso: obtener el perfil del usuario actualmente autenticado.
 */
class GetUserProfileUseCase @Inject constructor(
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): Result<User> {
        val userId = authRepository.getCurrentUserId()
            ?: return Result.failure(IllegalStateException("No hay usuario autenticado"))
        return userRepository.getUserById(userId)
    }
}
