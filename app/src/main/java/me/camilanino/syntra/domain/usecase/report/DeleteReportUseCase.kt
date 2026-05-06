package me.camilanino.syntra.domain.usecase.report

import me.camilanino.syntra.domain.model.UserRole
import me.camilanino.syntra.domain.repository.AuthRepository
import me.camilanino.syntra.domain.repository.ReportRepository
import me.camilanino.syntra.domain.repository.UserRepository
import javax.inject.Inject

/**
 * Caso de uso: eliminar un reporte.
 *
 * Solo el creador del reporte o un agente de transito pueden eliminarlo.
 * Esta regla de negocio se valida aqui antes de delegar.
 */
class DeleteReportUseCase @Inject constructor(
    private val reportRepository: ReportRepository,
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(reportId: String): Result<Unit> {
        if (reportId.isBlank()) {
            return Result.failure(IllegalArgumentException("El ID del reporte es obligatorio"))
        }

        val currentUserId = authRepository.getCurrentUserId()
            ?: return Result.failure(IllegalStateException("No hay usuario autenticado"))

        val report = reportRepository.getReportById(reportId).getOrElse {
            return Result.failure(it)
        }

        val user = userRepository.getUserById(currentUserId).getOrElse {
            return Result.failure(it)
        }

        val isOwner = report.userId == currentUserId
        val isAgent = user.role == UserRole.AGENTE

        if (!isOwner && !isAgent) {
            return Result.failure(SecurityException("Solo el creador o un agente pueden eliminar el reporte"))
        }

        return reportRepository.deleteReport(reportId)
    }
}
