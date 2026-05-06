package me.camilanino.syntra.domain.usecase.report

import me.camilanino.syntra.domain.model.Report
import me.camilanino.syntra.domain.repository.ReportRepository
import javax.inject.Inject

/**
 * Caso de uso: obtener un reporte especifico por su ID.
 */
class GetReportByIdUseCase @Inject constructor(
    private val reportRepository: ReportRepository
) {
    suspend operator fun invoke(reportId: String): Result<Report> {
        if (reportId.isBlank()) {
            return Result.failure(IllegalArgumentException("El ID del reporte es obligatorio"))
        }
        return reportRepository.getReportById(reportId)
    }
}
