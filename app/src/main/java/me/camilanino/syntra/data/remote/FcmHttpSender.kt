package me.camilanino.syntra.data.remote

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Envia notificaciones push via Firebase Cloud Messaging HTTP v1.
 *
 * Migrado desde ui/screens/FcmHttpSender.kt. Antes era un object;
 * ahora es una clase @Singleton inyectable. Soporta titulo y cuerpo
 * dinamicos (la version anterior los tenia hardcodeados).
 */
@Singleton
class FcmHttpSender @Inject constructor() {

    private val client = OkHttpClient()

    suspend fun sendNotification(
        accessToken: String,
        deviceToken: String,
        title: String,
        body: String,
        extraData: Map<String, String> = emptyMap()
    ): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            Log.i(TAG, "Enviando notificacion FCM a token=${deviceToken.take(8)}...")

            val jsonMessage = JSONObject().apply {
                put("message", JSONObject().apply {
                    put("token", deviceToken)
                    put("notification", JSONObject().apply {
                        put("title", title)
                        put("body", body)
                    })
                    if (extraData.isNotEmpty()) {
                        put("data", JSONObject(extraData.toMap()))
                    }
                })
            }

            val requestBody = jsonMessage.toString()
                .toRequestBody("application/json; charset=utf-8".toMediaType())

            val request = Request.Builder()
                .url(FCM_URL)
                .addHeader("Authorization", "Bearer $accessToken")
                .addHeader("Content-Type", "application/json")
                .post(requestBody)
                .build()

            val response = client.newCall(request).execute()
            if (response.isSuccessful) {
                Log.i(TAG, "Notificacion FCM enviada correctamente")
                Result.success(Unit)
            } else {
                val errorMsg = "FCM error ${response.code}: ${response.body?.string()}"
                Log.e(TAG, errorMsg)
                Result.failure(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Excepcion enviando FCM: ${e.message}", e)
            Result.failure(e)
        }
    }

    companion object {
        private const val TAG = "FcmHttpSender"
        // URL FCM v1 con el project ID de Syntra
        private const val FCM_URL =
            "https://fcm.googleapis.com/v1/projects/loginproyecto-69207/messages:send"
    }
}