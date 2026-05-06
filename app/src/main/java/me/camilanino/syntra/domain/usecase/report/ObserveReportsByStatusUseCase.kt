package me.camilanino.syntra.domain.usecase.report

import kotlinx.coroutines.flow.Flow
import me.camilanino.syntra.domain.model.Report
import me.camilanino.syntra.domain.model.ReportStatus
import me.camilanino.syntra.domain.repository.ReportRepository
import javax.inject.Inject

/**
 * Caso de uso: observar reportes filtrados por estado.
 *
 * Util para que el agente vea solo los pendientes, los en revision,
 * o los resueltos.
 */
class ObserveReportsByStatusUseCase @Inject constructor(
    private val reportRepository: ReportRepository
) {
    operator fun invoke(status: ReportStatus): Flow<List<Report>> =
        reportRepository.observeReportsByStatus(status)
}
