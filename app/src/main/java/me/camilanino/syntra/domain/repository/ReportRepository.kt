package me.camilanino.syntra.domain.repository

import kotlinx.coroutines.flow.Flow
import me.camilanino.syntra.domain.model.Report
import me.camilanino.syntra.domain.model.ReportStatus

/**
 * Contrato del repositorio de reportes de semaforos.
 *
 * Es la entidad central del dominio. Define todas las operaciones
 * sobre los reportes (creacion, listado, cambio de estado).
 */
interface ReportRepository {

    /** Crea un nuevo reporte. Devuelve el reporte creado con su ID asignado. */
    suspend fun createReport(report: Report): Result<Report>

    /** Obtiene un reporte por su ID. */
    suspend fun getReportById(reportId: String): Result<Report>

    /** Observa todos los reportes de un usuario especifico (su historial). */
    fun observeReportsByUser(userId: String): Flow<List<Report>>

    /** Observa todos los reportes del sistema (vista de agente de transito). */
    fun observeAllReports(): Flow<List<Report>>

    /** Observa los reportes filtrados por estado. */
    fun observeReportsByStatus(status: ReportStatus): Flow<List<Report>>

    /** Cambia el estado de un reporte (lo hace un agente de transito). */
    suspend fun updateReportStatus(
        reportId: String,
        newStatus: ReportStatus,
        agentId: String
    ): Result<Unit>

    /** Elimina un reporte (solo el creador o un agente). */
    suspend fun deleteReport(reportId: String): Result<Unit>
}
