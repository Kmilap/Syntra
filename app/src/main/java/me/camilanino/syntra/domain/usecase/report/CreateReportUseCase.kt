package me.camilanino.syntra.domain.usecase.report

import me.camilanino.syntra.domain.model.Location
import me.camilanino.syntra.domain.model.Report
import me.camilanino.syntra.domain.repository.AuthRepository
import me.camilanino.syntra.domain.repository.ReportRepository
import me.camilanino.syntra.domain.repository.StorageRepository
import me.camilanino.syntra.domain.repository.UserRepository
import javax.inject.Inject

/**
 * Caso de uso: crear un nuevo reporte de semaforo danado.
 *
 * Este es el caso de uso mas complejo del dominio porque orquesta
 * tres repositorios:
 *  1. Sube la imagen al StorageRepository (si hay).
 *  2. Obtiene el nombre del usuario desde UserRepository.
 *  3. Crea el reporte en ReportRepository con todos los datos.
 *
 * Aplica validaciones de negocio antes de cualquier operacion remota.
 */
class CreateReportUseCase @Inject constructor(
    private val reportRepository: ReportRepository,
    private val storageRepository: StorageRepository,
    private val authRepository: AuthRepository,
    private val userRepository: UserRepository
) {
    suspend operator fun invoke(
        description: String,
        location: Location,
        localImageUri: String?
    ): Result<Report> {
        // 1. Validaciones de negocio
        if (description.isBlank()) {
            return Result.failure(IllegalArgumentException("La descripcion es obligatoria"))
        }
        if (description.trim().length < 10) {
            return Result.failure(IllegalArgumentException("La descripcion debe tener al menos 10 caracteres"))
        }
        if (!location.isValid()) {
            return Result.failure(IllegalArgumentException("La ubicacion no es valida"))
        }

        // 2. Obtener usuario actual
        val userId = authRepository.getCurrentUserId()
            ?: return Result.failure(IllegalStateException("No hay usuario autenticado"))

        val userResult = userRepository.getUserById(userId)
        val user = userResult.getOrElse {
            return Result.failure(it)
        }

        // 3. Subir imagen si existe
        val imageUrl: String? = if (!localImageUri.isNullOrBlank()) {
            val remotePath = "reports/${userId}_${System.currentTimeMillis()}.jpg"
            val uploadResult = storageRepository.uploadImage(localImageUri, remotePath)
            uploadResult.getOrElse {
                return Result.failure(it)
            }
        } else null

        // 4. Crear el reporte
        val report = Report(
            id = "",
            userId = userId,
            userName = user.fullName,
            description = description.trim(),
            location = location,
            imageUrl = imageUrl
        )
        return reportRepository.createReport(report)
    }
}
