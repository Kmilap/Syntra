package me.camilanino.syntra.domain.usecase.auth

import me.camilanino.syntra.domain.model.User
import me.camilanino.syntra.domain.repository.AuthRepository
import javax.inject.Inject

/**
 * Caso de uso: iniciar sesion en Syntra.
 *
 * Encapsula la logica de negocio del login, incluyendo validaciones
 * de formato de email y reglas de la app, antes de delegar al repositorio.
 */
class LoginUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(email: String, password: String): Result<User> {
        if (email.isBlank() || password.isBlank()) {
            return Result.failure(IllegalArgumentException("Email y contrasena son obligatorios"))
        }
        if (!email.matches(EMAIL_REGEX)) {
            return Result.failure(IllegalArgumentException("Formato de email invalido"))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("La contrasena debe tener al menos 6 caracteres"))
        }
        return authRepository.login(email.trim(), password)
    }

    companion object {
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}
