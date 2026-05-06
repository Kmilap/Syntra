package me.camilanino.syntra.domain.usecase.user

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import me.camilanino.syntra.domain.model.User
import me.camilanino.syntra.domain.repository.AuthRepository
import me.camilanino.syntra.domain.repository.UserRepository
import javax.inject.Inject

/**
 * Caso de uso: observar el perfil del usuario actual de forma reactiva.
 *
 * Emite cada vez que cambian los datos del perfil. Si no hay sesion,
 * emite null.
 */
class ObserveUserProfileUseCase @Inject constructor(
    private val userRepository: UserRepository,
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Flow<User?> {
        val userId = authRepository.getCurrentUserId() ?: return flowOf(null)
        return userRepository.observeUserById(userId)
    }
}
