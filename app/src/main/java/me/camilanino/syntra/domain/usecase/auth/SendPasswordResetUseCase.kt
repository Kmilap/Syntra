package me.camilanino.syntra.domain.usecase.auth

import me.camilanino.syntra.domain.repository.AuthRepository
import javax.inject.Inject

/**
 * Caso de uso: enviar correo de restablecimiento de contrasena.
 *
 * Valida el formato del email antes de invocar al repositorio.
 */
class SendPasswordResetUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String): Result<Unit> {
        if (email.isBlank()) {
            return Result.failure(IllegalArgumentException("El email es obligatorio"))
        }
        if (!email.matches(EMAIL_REGEX)) {
            return Result.failure(IllegalArgumentException("Formato de email invalido"))
        }
        return authRepository.sendPasswordReset(email.trim())
    }

    companion object {
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}
