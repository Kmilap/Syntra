package me.camilanino.syntra.domain.model

/**
 * Estados posibles de un reporte de semaforo en Syntra.
 *
 * Estos valores corresponden a los estados reales almacenados
 * en Firestore (campo "status" del documento de reporte).
 */
enum class ReportStatus {
    OPERATIVO,       // El semaforo funciona correctamente (resuelto)
    INSPECCION,      // En revision por agente de transito
    FALLA_CRITICA;   // Reporte nuevo / pendiente / urgente

    /** Devuelve el valor exacto como esta en Firestore. */
    fun toFirestoreValue(): String = name.lowercase()

    companion object {
        fun fromFirestoreValue(value: String?): ReportStatus = when (value?.lowercase()) {
            "operativo" -> OPERATIVO
            "inspeccion" -> INSPECCION
            "falla_critica" -> FALLA_CRITICA
            else -> FALLA_CRITICA
        }

        fun fromUiLabel(label: String?): ReportStatus = when (label?.lowercase()) {
            "operativo" -> OPERATIVO
            "inspeccion", "inspección" -> INSPECCION
            else -> FALLA_CRITICA
        }
    }
}
