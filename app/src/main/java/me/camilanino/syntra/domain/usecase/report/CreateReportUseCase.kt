package me.camilanino.syntra.domain.usecase.report

import me.camilanino.syntra.domain.model.Location
import me.camilanino.syntra.domain.model.ReportStatus
import me.camilanino.syntra.domain.repository.AuthRepository
import me.camilanino.syntra.domain.repository.ReportRepository
import me.camilanino.syntra.domain.repository.UserRepository
import javax.inject.Inject

/**
 * Caso de uso: crear un nuevo reporte de semaforo.
 *
 * Aplica validaciones de negocio antes de delegar al repositorio,
 * el cual se encarga de subir las fotos y persistir el documento.
 */
class CreateReportUseCase @Inject constructor(
    private val reportRepository: ReportRepository,
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(
        address: String,
        description: String,
        location: Location?,
        status: ReportStatus = ReportStatus.FALLA_CRITICA,
        localPhotoUris: List<String> = emptyList()
    ): Result<String> {
        // Validaciones de negocio
        if (address.isBlank()) {
            return Result.failure(IllegalArgumentException("La direccion es obligatoria"))
        }
        if (description.isBlank()) {
            return Result.failure(IllegalArgumentException("La descripcion es obligatoria"))
        }
        if (description.trim().length < 10) {
            return Result.failure(IllegalArgumentException("La descripcion debe tener al menos 10 caracteres"))
        }
        if (location != null && !location.isValid()) {
            return Result.failure(IllegalArgumentException("La ubicacion no es valida"))
        }

        // Obtener usuario actual
        val userId = authRepository.getCurrentUserId()
            ?: return Result.failure(IllegalStateException("No hay usuario autenticado"))

        val user = userRepository.getUserById(userId).getOrElse {
            return Result.failure(it)
        }

        // Delegar al repositorio
        return reportRepository.createReport(
            reporterUid = userId,
            role = user.role.name.lowercase(),
            status = status,
            address = address.trim(),
            description = description.trim(),
            latitude = location?.latitude,
            longitude = location?.longitude,
            localPhotoUris = localPhotoUris
        )
    }
}
