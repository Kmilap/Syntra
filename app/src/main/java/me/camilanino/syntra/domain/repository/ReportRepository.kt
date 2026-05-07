package me.camilanino.syntra.domain.repository

import kotlinx.coroutines.flow.Flow
import me.camilanino.syntra.domain.model.Report
import me.camilanino.syntra.domain.model.ReportStats
import me.camilanino.syntra.domain.model.ReportStatus

/**
 * Contrato del repositorio de reportes de semaforos.
 *
 * Define todas las operaciones del negocio sobre reportes:
 * crear, listar, observar, cambiar estado, eliminar y estadisticas.
 */
interface ReportRepository {

    /**
     * Crea un nuevo reporte y opcionalmente sube sus fotos.
     *
     * @return ID del reporte creado.
     */
    suspend fun createReport(
        reporterUid: String,
        role: String,
        status: ReportStatus,
        address: String,
        description: String,
        latitude: Double?,
        longitude: Double?,
        localPhotoUris: List<String> = emptyList()
    ): Result<String>

    /** Obtiene un reporte por su ID. */
    suspend fun getReportById(reportId: String): Result<Report>

    /** Observa los reportes creados por un usuario especifico. */
    fun observeReportsByUser(userId: String): Flow<List<Report>>

    /** Observa todos los reportes del sistema. */
    fun observeAllReports(): Flow<List<Report>>

    /** Observa los reportes con un estado especifico. */
    fun observeReportsByStatus(status: ReportStatus): Flow<List<Report>>

    /** Cambia el estado de un reporte. */
    suspend fun updateReportStatus(
        reportId: String,
        newStatus: ReportStatus
    ): Result<Unit>

    /** Elimina un reporte (incluye fotos en Storage y subcoleccion). */
    suspend fun deleteReport(reportId: String): Result<Unit>

    /** Obtiene estadisticas agregadas del sistema. */
    suspend fun getReportStats(): Result<ReportStats>
}
