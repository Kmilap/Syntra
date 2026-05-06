package me.camilanino.syntra.domain.usecase.feedback

import me.camilanino.syntra.domain.model.Feedback
import me.camilanino.syntra.domain.repository.AuthRepository
import me.camilanino.syntra.domain.repository.FeedbackRepository
import javax.inject.Inject

/**
 * Caso de uso: enviar retroalimentacion del usuario sobre la app.
 *
 * Construye el Feedback con el ID del usuario actual y aplica
 * validaciones antes de delegar al repositorio.
 */
class SubmitFeedbackUseCase @Inject constructor(
    private val feedbackRepository: FeedbackRepository,
    private val authRepository: AuthRepository
) {
    suspend operator fun invoke(message: String, rating: Int? = null): Result<Unit> {
        if (message.isBlank()) {
            return Result.failure(IllegalArgumentException("El mensaje no puede estar vacio"))
        }
        if (rating != null && rating !in 1..5) {
            return Result.failure(IllegalArgumentException("La calificacion debe estar entre 1 y 5"))
        }

        val userId = authRepository.getCurrentUserId()
            ?: return Result.failure(IllegalStateException("No hay usuario autenticado"))

        val feedback = Feedback(
            id = "",
            userId = userId,
            message = message.trim(),
            rating = rating
        )

        if (!feedback.isValid) {
            return Result.failure(IllegalArgumentException("El feedback no es valido"))
        }

        return feedbackRepository.submitFeedback(feedback)
    }
}
