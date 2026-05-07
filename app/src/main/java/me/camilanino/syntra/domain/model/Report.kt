package me.camilanino.syntra.domain.model

/**
 * Reporte de un semaforo en Syntra.
 *
 * Es la entidad central del dominio. Sus campos coinciden con la
 * estructura real de la coleccion "reports" en Firestore.
 *
 * @property id Identificador unico del reporte (asignado por Firestore).
 * @property reporterUid UID del usuario que creo el reporte.
 * @property role Rol del reportante al momento de crear ("usuario", "agente").
 * @property status Estado actual del reporte.
 * @property address Direccion legible del semaforo.
 * @property description Descripcion de la falla.
 * @property location Coordenadas geograficas (lat/lng), opcional.
 * @property photoUrls URLs de descarga de las fotos subidas.
 * @property photosCount Cantidad de fotos asociadas.
 * @property createdAtMillis Timestamp de creacion (epoch millis), null si aun no asignado.
 * @property updatedAtMillis Timestamp de la ultima actualizacion (epoch millis).
 */
data class Report(
    val id: String,
    val reporterUid: String,
    val role: String,
    val status: ReportStatus = ReportStatus.FALLA_CRITICA,
    val address: String,
    val description: String,
    val location: Location? = null,
    val photoUrls: List<String> = emptyList(),
    val photosCount: Long = 0L,
    val createdAtMillis: Long? = null,
    val updatedAtMillis: Long? = null
) {
    val hasPhotos: Boolean get() = photoUrls.isNotEmpty()
    val isOperativo: Boolean get() = status == ReportStatus.OPERATIVO
    val isFallaCritica: Boolean get() = status == ReportStatus.FALLA_CRITICA
    val isInspeccion: Boolean get() = status == ReportStatus.INSPECCION
}
