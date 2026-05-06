package me.camilanino.syntra.domain.usecase.auth

import me.camilanino.syntra.domain.model.User
import me.camilanino.syntra.domain.model.UserRole
import me.camilanino.syntra.domain.repository.AuthRepository
import javax.inject.Inject

/**
 * Caso de uso: registrar un nuevo usuario en Syntra.
 *
 * Aplica validaciones de negocio (email valido, contrasena fuerte,
 * nombre completo presente) antes de crear la cuenta.
 */
class RegisterUseCase @Inject constructor(
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(
        email: String,
        password: String,
        fullName: String,
        phone: String?,
        role: UserRole
    ): Result<User> {
        if (email.isBlank() || password.isBlank() || fullName.isBlank()) {
            return Result.failure(IllegalArgumentException("Email, contrasena y nombre son obligatorios"))
        }
        if (!email.matches(EMAIL_REGEX)) {
            return Result.failure(IllegalArgumentException("Formato de email invalido"))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("La contrasena debe tener al menos 6 caracteres"))
        }
        if (fullName.trim().length < 3) {
            return Result.failure(IllegalArgumentException("El nombre debe tener al menos 3 caracteres"))
        }
        return authRepository.register(
            email = email.trim(),
            password = password,
            fullName = fullName.trim(),
            phone = phone?.trim()?.takeIf { it.isNotBlank() },
            role = role
        )
    }

    companion object {
        private val EMAIL_REGEX = Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    }
}
