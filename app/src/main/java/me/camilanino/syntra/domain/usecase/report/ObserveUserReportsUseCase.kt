package me.camilanino.syntra.domain.usecase.report

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import me.camilanino.syntra.domain.model.Report
import me.camilanino.syntra.domain.repository.AuthRepository
import me.camilanino.syntra.domain.repository.ReportRepository
import javax.inject.Inject

/**
 * Caso de uso: observar el historial de reportes del usuario actual.
 *
 * Si no hay usuario autenticado, devuelve un flow vacio.
 */
class ObserveUserReportsUseCase @Inject constructor(
    private val reportRepository: ReportRepository,
    private val authRepository: AuthRepository
) {
    operator fun invoke(): Flow<List<Report>> {
        val userId = authRepository.getCurrentUserId() ?: return flowOf(emptyList())
        return reportRepository.observeReportsByUser(userId)
    }
}
