package app.geminiphonepilot.mobile.core

import com.google.genai.kotlin.Client
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Small first-milestone adapter around the official Google Gen AI Kotlin SDK.
 * The credential is passed at runtime and is never read from BuildConfig.
 */
class GeminiTextClient(
    private val apiKey: String,
    private val model: String = DEFAULT_MODEL
) {
    suspend fun answer(userText: String): String = withContext(Dispatchers.IO) {
        require(apiKey.isNotBlank()) { "Gemini API key is missing." }
        require(userText.isNotBlank()) { "Message cannot be empty." }

        try {
            Client(apiKey = apiKey).use { client ->
                val prompt = """
                    You are Gemini Phone Pilot, a helpful voice-first Android assistant.
                    Reply in the same language as the user. Prefer clear, spoken-style Hindi
                    when the user writes or speaks Hindi. Be honest about your capabilities.
                    This build can answer questions, but it cannot yet execute phone actions.
                    Never claim that you opened an app, tapped something, sent a message, or
                    changed a device setting unless a real device-action result confirms it.

                    User message:
                    $userText
                """.trimIndent()

                client.models.generateContent(
                    model = model,
                    text = prompt
                ).text?.trim()?.takeIf { it.isNotEmpty() }
                    ?: "मुझे इस बार कोई टेक्स्ट उत्तर नहीं मिला। कृपया दोबारा पूछें।"
            }
        } catch (exception: Exception) {
            val detail = exception.message.orEmpty()
            throw IllegalStateException(
                when {
                    detail.contains("401") || detail.contains("403") ->
                        "Gemini API key अस्वीकार हुई है। AI Studio में key और API access जाँचें।"
                    detail.contains("429") ->
                        "Gemini की request limit पूरी हो गई है। थोड़ी देर बाद फिर प्रयास करें।"
                    detail.contains("Unable to resolve") || detail.contains("UnknownHost") ->
                        "इंटरनेट कनेक्शन उपलब्ध नहीं है। नेटवर्क जाँचें।"
                    else -> "Gemini से संपर्क नहीं हो पाया। नेटवर्क और API key जाँचकर फिर प्रयास करें।"
                },
                exception
            )
        }
    }

    private companion object {
        const val DEFAULT_MODEL = "gemini-3.8-flash"
    }
}
