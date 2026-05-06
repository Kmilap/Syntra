package me.camilanino.syntra.domain.model

/**
 * Usuario del sistema Syntra.
 *
 * Representa tanto a ciudadanos como a agentes de tránsito.
 * Es un modelo de dominio puro: no contiene referencias a Firebase
 * ni a ninguna tecnología de persistencia.
 *
 * @property id Identificador único del usuario (UID de auth).
 * @property email Correo electrónico (login).
 * @property fullName Nombre completo del usuario.
 * @property phone Teléfono de contacto (opcional).
 * @property role Rol del usuario en el sistema.
 * @property profileImageUrl URL de la foto de perfil (opcional).
 * @property createdAt Timestamp de creación de la cuenta (epoch millis).
 */
data class User(
    val id: String,
    val email: String,
    val fullName: String,
    val phone: String? = null,
    val role: UserRole = UserRole.CIUDADANO,
    val profileImageUrl: String? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    val isAgente: Boolean get() = role == UserRole.AGENTE
    val isCiudadano: Boolean get() = role == UserRole.CIUDADANO
}
