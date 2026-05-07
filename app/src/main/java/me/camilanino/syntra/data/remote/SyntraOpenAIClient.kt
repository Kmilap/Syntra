package me.camilanino.syntra.data.remote

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import me.camilanino.syntra.data.local.ChatbotSessionManager
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Cliente de alto nivel que envuelve OpenAIServiceSyntra.
 *
 * Reemplaza la funcion global getSyntraAIResponse(...) original por una
 * clase inyectable. Mantiene exactamente la misma logica de negocio:
 * construye el prompt con el rol y el historial, llama a OpenAI, guarda
 * la interaccion en el session manager y devuelve la respuesta.
 */
@Singleton
class SyntraOpenAIClient @Inject constructor(
    private val sessionManager: ChatbotSessionManager
) {

    suspend fun getResponse(
        apiKey: String,
        userMessage: String,
        role: String
    ): String = withContext(Dispatchers.IO) {
        try {
            val service = createOpenAIServiceSyntra(apiKey)

            val history = sessionManager.getConversationHistory(role)

            val systemPrompt = when (role.lowercase()) {
                "usuario" ->
                    "Eres SyntraBot, un asistente amable que ayuda a los ciudadanos a reportar fallas en semaforos, consultar el mapa y revisar sus reportes."
                "agente" ->
                    "Eres SyntraBot, un asistente experto en apoyo al personal de transito. Ayudas a revisar reportes, actualizar estados y consultar estadisticas."
                else ->
                    "Eres SyntraBot, un asistente que brinda ayuda general sobre la aplicacion Syntra."
            }

            val conversationHistory = history.joinToString("\n") { (sender, message) ->
                "${if (sender == "user") "Usuario" else "SyntraBot"}: $message"
            }

            val fullPrompt = """
                $systemPrompt
                Contexto reciente de la conversacion:
                $conversationHistory

                Usuario: $userMessage
                SyntraBot:
            """.trimIndent()

            val request = ChatRequestAPI(
                model = "gpt-3.5-turbo",
                messages = listOf(
                    ChatMessageAPI("system", fullPrompt),
                    ChatMessageAPI("user", userMessage)
                )
            )

            val response = service.getChatCompletion(request)

            val aiResponse = response.choices.firstOrNull()?.message?.content?.trim()
                ?: "No entendi tu mensaje, podrias reformularlo?"

            sessionManager.addMessage(role, "user", userMessage)
            sessionManager.addMessage(role, "bot", aiResponse)

            aiResponse
        } catch (e: Exception) {
            e.printStackTrace()
            "Ocurrio un error al conectar con el servidor de SyntraBot."
        }
    }
}