package me.camilanino.syntra.data.repository

import android.net.Uri
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import me.camilanino.syntra.data.mapper.buildReportFirestoreData
import me.camilanino.syntra.data.mapper.toReport
import me.camilanino.syntra.domain.model.Report
import me.camilanino.syntra.domain.model.ReportStats
import me.camilanino.syntra.domain.model.ReportStatus
import me.camilanino.syntra.domain.repository.ReportRepository
import java.util.Calendar
import java.util.Date
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Implementacion concreta de ReportRepository usando Firestore + Storage.
 *
 * Es el corazon de la capa de datos de Syntra. Maneja todo el ciclo de
 * vida de un reporte: creacion, subida de fotos, observacion reactiva,
 * cambio de estado, eliminacion y estadisticas.
 */
@Singleton
class ReportRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val storage: FirebaseStorage,
    private val storageRepository: StorageRepositoryImpl
) : ReportRepository {

    override suspend fun createReport(
        reporterUid: String,
        role: String,
        status: ReportStatus,
        address: String,
        description: String,
        latitude: Double?,
        longitude: Double?,
        localPhotoUris: List<String>
    ): Result<String> {
        return try {
            // 1. Crear el documento principal del reporte
            val ref = firestore.collection(REPORTS_COLLECTION).document()
            val data = buildReportFirestoreData(
                reporterUid = reporterUid,
                role = role,
                status = status,
                address = address,
                description = description,
                latitude = latitude,
                longitude = longitude
            )
            ref.set(data).await()
            val reportId = ref.id

            // 2. Subir fotos si las hay
            if (localPhotoUris.isNotEmpty()) {
                uploadPhotosForReport(reportId, reporterUid, localPhotoUris)
            }

            Result.success(reportId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun uploadPhotosForReport(
        reportId: String,
        uploaderUid: String,
        localUris: List<String>
    ) {
        for (uriString in localUris) {
            try {
                val photoId = "photo_${System.currentTimeMillis()}_${UUID.randomUUID()}.jpg"
                val path = "reports/$reportId/$photoId"
                val photoRef = storage.reference.child(path)
                photoRef.putFile(Uri.parse(uriString)).await()
                val downloadUrl = photoRef.downloadUrl.await().toString()

                // Subdocumento de la foto
                firestore.collection(REPORTS_COLLECTION)
                    .document(reportId)
                    .collection(PHOTOS_SUBCOLLECTION)
                    .document(photoId)
                    .set(
                        mapOf(
                            "url" to downloadUrl,
                            "storagePath" to path,
                            "uploadedAt" to FieldValue.serverTimestamp(),
                            "uploaderUid" to uploaderUid
                        )
                    )
                    .await()

                // Actualizar arrayUnion + counter en el documento principal
                firestore.collection(REPORTS_COLLECTION).document(reportId)
                    .update(
                        mapOf(
                            "photosCount" to FieldValue.increment(1),
                            "photoUrls" to FieldValue.arrayUnion(downloadUrl),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    .await()
            } catch (_: Exception) {
                // Si falla una foto, continuamos con las demas
            }
        }
    }

    override suspend fun getReportById(reportId: String): Result<Report> {
        return try {
            val doc = firestore.collection(REPORTS_COLLECTION).document(reportId).get().await()
            if (!doc.exists()) {
                Result.failure(NoSuchElementException("Reporte $reportId no encontrado"))
            } else {
                Result.success(doc.toReport())
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override fun observeReportsByUser(userId: String): Flow<List<Report>> = callbackFlow {
        val registration = firestore.collection(REPORTS_COLLECTION)
            .whereEqualTo("reporterUid", userId)
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val reports = snapshot?.documents?.map { it.toReport() } ?: emptyList()
                trySend(reports)
            }
        awaitClose { registration.remove() }
    }

    override fun observeAllReports(): Flow<List<Report>> = callbackFlow {
        val registration = firestore.collection(REPORTS_COLLECTION)
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val reports = snapshot?.documents?.map { it.toReport() } ?: emptyList()
                trySend(reports)
            }
        awaitClose { registration.remove() }
    }

    override fun observeReportsByStatus(status: ReportStatus): Flow<List<Report>> = callbackFlow {
        val registration = firestore.collection(REPORTS_COLLECTION)
            .whereEqualTo("status", status.toFirestoreValue())
            .orderBy("updatedAt", Query.Direction.DESCENDING)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                val reports = snapshot?.documents?.map { it.toReport() } ?: emptyList()
                trySend(reports)
            }
        awaitClose { registration.remove() }
    }

    override suspend fun updateReportStatus(
        reportId: String,
        newStatus: ReportStatus
    ): Result<Unit> {
        return try {
            firestore.collection(REPORTS_COLLECTION).document(reportId)
                .update(
                    mapOf(
                        "status" to newStatus.toFirestoreValue(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun deleteReport(reportId: String): Result<Unit> {
        return try {
            // 1. Borrar archivos en Storage (recursivo)
            storageRepository.deleteFolderRecursive("reports/$reportId")

            // 2. Borrar subcoleccion /photos por lotes
            val photosColl = firestore.collection(REPORTS_COLLECTION)
                .document(reportId)
                .collection(PHOTOS_SUBCOLLECTION)
            var page = photosColl.limit(500).get().await()
            while (!page.isEmpty) {
                val batch = firestore.batch()
                for (doc in page.documents) batch.delete(doc.reference)
                batch.commit().await()
                page = photosColl.limit(500).get().await()
            }

            // 3. Borrar el documento del reporte
            firestore.collection(REPORTS_COLLECTION).document(reportId).delete().await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getReportStats(): Result<ReportStats> {
        return try {
            val coll = firestore.collection(REPORTS_COLLECTION)

            val operativoSnap = coll.whereEqualTo("status", "operativo").get().await()
            val inspeccionSnap = coll.whereEqualTo("status", "inspeccion").get().await()
            val urgenteSnap = coll.whereEqualTo("status", "falla_critica").get().await()

            val fixed = operativoSnap.size()
            val inspection = inspeccionSnap.size()
            val urgent = urgenteSnap.size()
            val total = fixed + inspection + urgent

            // Inicio del semestre fiscal actual
            val cal = Calendar.getInstance().apply {
                val m = get(Calendar.MONTH)
                val startMonth = if (m < 6) Calendar.JANUARY else Calendar.JULY
                set(Calendar.MONTH, startMonth)
                set(Calendar.DAY_OF_MONTH, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val sinceTs = Timestamp(cal.time)

            val semSnap = coll.whereGreaterThan("updatedAt", sinceTs).get().await()
            val solvedSemester = semSnap.documents.count { it.getString("status") == "operativo" }

            Result.success(
                ReportStats(
                    total = total,
                    fixed = fixed,
                    inspection = inspection,
                    urgent = urgent,
                    solvedSemester = solvedSemester
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    companion object {
        private const val REPORTS_COLLECTION = "reports"
        private const val PHOTOS_SUBCOLLECTION = "photos"
    }
}