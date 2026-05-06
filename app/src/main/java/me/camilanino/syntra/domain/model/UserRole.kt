package me.camilanino.syntra.domain.model

/**
 * Roles posibles de un usuario en Syntra.
 *
 * - CIUDADANO: usuario común que reporta semáforos dañados.
 * - AGENTE: autoridad de tránsito que gestiona los reportes.
 */
enum class UserRole {
    CIUDADANO,
    AGENTE;

    companion object {
        fun fromString(value: String?): UserRole = when (value?.lowercase()) {
            "agente", "transito", "tránsito" -> AGENTE
            else -> CIUDADANO
        }
    }
}
