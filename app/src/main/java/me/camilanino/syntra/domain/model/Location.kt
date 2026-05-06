package me.camilanino.syntra.domain.model

/**
 * Ubicación geográfica de un reporte.
 *
 * Modelo de dominio puro: independiente de Google Maps o cualquier SDK.
 *
 * @property latitude Latitud en grados decimales.
 * @property longitude Longitud en grados decimales.
 * @property address Dirección legible obtenida por geocoding inverso (opcional).
 */
data class Location(
    val latitude: Double,
    val longitude: Double,
    val address: String? = null
) {
    fun isValid(): Boolean =
        latitude in -90.0..90.0 && longitude in -180.0..180.0
}
