package me.camilanino.syntra.domain.usecase.auth

import kotlinx.coroutines.flow.Flow
import me.camilanino.syntra.domain.model.User
import me.camilanino.syntra.domain.repository.AuthRepository
import javax.inject.Inject

/**
 * Caso de uso: observar el usuario actualmente autenticado.
 *
 * Devuelve un Flow que emite el User cuando hay sesion activa,
 * o null cuando no la hay. Usado por la UI para reaccionar a
 * cambios de sesion (login, logout, expiracion de token).
 */
class ObserveCurrentUserUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Flow<User?> = authRepository.observeCurrentUser()
}
