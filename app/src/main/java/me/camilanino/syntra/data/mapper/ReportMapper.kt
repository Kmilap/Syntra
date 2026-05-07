package me.camilanino.syntra.data.mapper

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import me.camilanino.syntra.domain.model.Location
import me.camilanino.syntra.domain.model.Report
import me.camilanino.syntra.domain.model.ReportStatus

/**
 * Mappers entre Firestore y el modelo de dominio Report.
 *
 * Estos mappers son la unica frontera donde Firestore conoce el
 * dominio. El resto del codigo de dominio NO sabe que existe Firebase.
 */

/**
 * Convierte un DocumentSnapshot de Firestore al modelo de dominio Report.
 */
fun DocumentSnapshot.toReport(): Report {
    val data = data ?: emptyMap<String, Any?>()
    val geo = data["geo"] as? Map<*, *>
    val lat = (geo?.get("lat") as? Number)?.toDouble()
    val lng = (geo?.get("lng") as? Number)?.toDouble()
    val address = data["address"] as? String ?: ""

    val location = if (lat != null && lng != null) {
        Location(latitude = lat, longitude = lng, address = address.takeIf { it.isNotBlank() })
    } else null

    @Suppress("UNCHECKED_CAST")
    val urls = (data["photoUrls"] as? List<*>)?.filterIsInstance<String>() ?: emptyList()

    return Report(
        id = id,
        reporterUid = data["reporterUid"] as? String ?: "",
        role = data["role"] as? String ?: "usuario",
        status = ReportStatus.fromFirestoreValue(data["status"] as? String),
        address = address,
        description = data["description"] as? String ?: "",
        location = location,
        photoUrls = urls,
        photosCount = (data["photosCount"] as? Number)?.toLong() ?: 0L,
        createdAtMillis = (data["createdAt"] as? Timestamp)?.toDate()?.time,
        updatedAtMillis = (data["updatedAt"] as? Timestamp)?.toDate()?.time
    )
}

/**
 * Construye el mapa que se persiste en Firestore al crear un reporte.
 *
 * Devuelve un HashMap<String, Any> compatible con FieldValue para los
 * timestamps del servidor.
 */
fun buildReportFirestoreData(
    reporterUid: String,
    role: String,
    status: ReportStatus,
    address: String,
    description: String,
    latitude: Double?,
    longitude: Double?
): HashMap<String, Any> {
    val data = hashMapOf<String, Any>(
        "reporterUid" to reporterUid,
        "role" to role,
        "status" to status.toFirestoreValue(),
        "address" to address,
        "description" to description,
        "photoUrls" to emptyList<String>(),
        "photosCount" to 0L,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
    if (latitude != null && longitude != null) {
        data["geo"] = mapOf("lat" to latitude, "lng" to longitude)
    }
    return data
}