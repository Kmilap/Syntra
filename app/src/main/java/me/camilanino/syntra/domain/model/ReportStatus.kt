package me.camilanino.syntra.domain.model

/**
 * Estados posibles de un reporte de semáforo en Syntra.
 *
 * Define el ciclo de vida del reporte desde su creación hasta su
 * resolución por parte de la autoridad de tránsito.
 */
enum class ReportStatus {
    PENDING,
    IN_REVIEW,
    RESOLVED;

    companion object {
        fun fromString(value: String?): ReportStatus = when (value?.uppercase()) {
            "PENDING", "PENDIENTE" -> PENDING
            "IN_REVIEW", "EN_REVISION", "EN REVISION" -> IN_REVIEW
            "RESOLVED", "SOLUCIONADO" -> RESOLVED
            else -> PENDING
        }
    }
}
