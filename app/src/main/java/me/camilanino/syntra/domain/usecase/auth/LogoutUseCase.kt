package me.camilanino.syntra.domain.usecase.auth

import me.camilanino.syntra.domain.repository.AuthRepository
import javax.inject.Inject

/**
 * Caso de uso: cerrar sesion del usuario actual.
 *
 * Operacion simple que delega al repositorio. Existe como UseCase
 * para mantener consistencia y facilitar futuras extensiones (por
 * ejemplo: limpiar cache local, cancelar suscripciones FCM, etc.).
 */
class LogoutUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(): Result<Unit> = authRepository.logout()
}
