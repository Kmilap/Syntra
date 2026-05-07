package me.camilanino.syntra.domain.model

/**
 * Estadisticas agregadas de reportes para el panel del agente de transito.
 *
 * @property total Total de reportes en el sistema.
 * @property fixed Reportes con estado OPERATIVO (resueltos).
 * @property inspection Reportes en estado INSPECCION.
 * @property urgent Reportes en estado FALLA_CRITICA.
 * @property solvedSemester Reportes resueltos en el semestre actual.
 */
data class ReportStats(
    val total: Int = 0,
    val fixed: Int = 0,
    val inspection: Int = 0,
    val urgent: Int = 0,
    val solvedSemester: Int = 0
) {
    val active: Int get() = inspection + urgent
    val fixedPercent: Int get() = if (total > 0) (fixed * 100 / total) else 0
}
