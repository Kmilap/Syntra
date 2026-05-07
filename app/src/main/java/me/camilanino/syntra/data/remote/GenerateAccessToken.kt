package me.camilanino.syntra.data.remote

import android.content.Context
import android.util.Log
import com.google.auth.oauth2.GoogleCredentials
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Genera un access token OAuth2 para autenticar contra Firebase Cloud
 * Messaging HTTP v1.
 *
 * Migrado desde ui/screens/GenerateAccessToken.kt. Antes era un object;
 * ahora es una clase @Singleton inyectable. La lectura del archivo
 * service-account.json y la generacion del token estan envueltas en
 * withContext(Dispatchers.IO) para no bloquear el hilo principal.
 */
@Singleton
class GenerateAccessToken @Inject constructor(
    @ApplicationContext private val context: Context
) {

    suspend fun getAccessToken(): String? = withContext(Dispatchers.IO) {
        try {
            Log.i(TAG, "Iniciando proceso de autenticacion FCM...")
            val inputStream = context.assets.open("service-account.json")
            val credentials = GoogleCredentials
                .fromStream(inputStream)
                .createScoped(listOf("https://www.googleapis.com/auth/firebase.messaging"))
            credentials.refreshIfExpired()
            val token = credentials.accessToken.tokenValue
            Log.i(TAG, "Token FCM generado correctamente")
            token
        } catch (e: Exception) {
            Log.e(TAG, "Error generando access token: ${e.message}", e)
            null
        }
    }

    companion object {
        private const val TAG = "GenerateAccessToken"
    }
}