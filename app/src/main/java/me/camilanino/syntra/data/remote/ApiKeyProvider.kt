package me.camilanino.syntra.data.remote

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.Properties
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Provee la API key de OpenAI leyendola desde local.properties (assets).
 *
 * Movido desde ui/screens/ApiKeyProvider.kt como parte del refactor a
 * Clean Architecture. El ApplicationContext se inyecta via Hilt.
 */
@Singleton
class ApiKeyProvider @Inject constructor(
    @ApplicationContext private val context: Context
) {
    fun getOpenAIKey(): String? {
        return try {
            val properties = Properties()
            val inputStream = context.assets.open("local.properties")
            properties.load(inputStream)
            properties.getProperty("OPENAI_API_KEY")
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}