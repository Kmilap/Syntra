package me.camilanino.syntra.domain.usecase.report

import kotlinx.coroutines.flow.Flow
import me.camilanino.syntra.domain.model.Report
import me.camilanino.syntra.domain.repository.ReportRepository
import javax.inject.Inject

/**
 * Caso de uso: observar todos los reportes del sistema.
 *
 * Pensado para la vista del agente de transito que necesita ver
 * el panel completo de reportes activos.
 */
class ObserveAllReportsUseCase @Inject constructor(
    private val reportRepository: ReportRepository
) {
    operator fun invoke(): Flow<List<Report>> = reportRepository.observeAllReports()
}
