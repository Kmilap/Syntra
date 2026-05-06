package me.camilanino.syntra.domain.model

/**
 * Reporte de un semáforo dañado o con falla.
 *
 * Es la entidad central del dominio Syntra.
 *
 * @property id Identificador único del reporte (asignado por el backend).
 * @property userId ID del ciudadano que creó el reporte.
 * @property userName Nombre del reportante (denormalizado para listados).
 * @property description Descripción de la falla.
 * @property location Ubicación geográfica del semáforo.
 * @property imageUrl URL de la evidencia fotográfica (opcional).
 * @property status Estado actual del reporte.
 * @property assignedAgentId ID del agente que está atendiendo el caso (opcional).
 * @property createdAt Timestamp de creación (epoch millis).
 * @property updatedAt Timestamp de la última actualización (epoch millis).
 */
data class Report(
    val id: String,
    val userId: String,
    val userName: String,
    val description: String,
    val location: Location,
    val imageUrl: String? = null,
    val status: ReportStatus = ReportStatus.PENDING,
    val assignedAgentId: String? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val hasImage: Boolean get() = !imageUrl.isNullOrBlank()
    val isResolved: Boolean get() = status == ReportStatus.RESOLVED
    val isPending: Boolean get() = status == ReportStatus.PENDING
}
