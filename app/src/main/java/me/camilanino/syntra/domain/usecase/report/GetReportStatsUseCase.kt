package me.camilanino.syntra.domain.usecase.report

import me.camilanino.syntra.domain.model.ReportStats
import me.camilanino.syntra.domain.repository.ReportRepository
import javax.inject.Inject

/**
 * Caso de uso: obtener estadisticas agregadas del sistema.
 *
 * Pensado para el panel del agente de transito (pantalla de estadisticas).
 */
class GetReportStatsUseCase @Inject constructor(
    private val reportRepository: ReportRepository
) {
    suspend operator fun invoke(): Result<ReportStats> = reportRepository.getReportStats()
}
