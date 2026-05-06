package me.camilanino.syntra.domain.usecase.report

import me.camilanino.syntra.domain.model.ReportStatus
import me.camilanino.syntra.domain.model.UserRole
import me.camilanino.syntra.domain.repository.AuthRepository
import me.camilanino.syntra.domain.repository.ReportRepository
import me.camilanino.syntra.domain.repository.UserRepository
import javax.inject.Inject

/**
 * Caso de uso: cambiar el estado de un reporte.
 *
 * Solo los agentes de transito pueden cambiar el estado de un reporte.
 * Esta regla de negocio se valida aqui antes de delegar al repositorio.
 */
class UpdateReportStatusUseCase @Inject constructor(
    private val reportRepository: ReportRepository,
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(
        reportId: String,
        newStatus: ReportStatus
    ): Result<Unit> {
        if (reportId.isBlank()) {
            return Result.failure(IllegalArgumentException("El ID del reporte es obligatorio"))
        }

        val agentId = authRepository.getCurrentUserId()
            ?: return Result.failure(IllegalStateException("No hay usuario autenticado"))

        val user = userRepository.getUserById(agentId).getOrElse {
            return Result.failure(it)
        }

        if (user.role != UserRole.AGENTE) {
            return Result.failure(SecurityException("Solo los agentes de transito pueden cambiar el estado"))
        }

        return reportRepository.updateReportStatus(reportId, newStatus, agentId)
    }
}
