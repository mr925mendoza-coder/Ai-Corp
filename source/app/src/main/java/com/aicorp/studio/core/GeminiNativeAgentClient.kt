package com.aicorp.studio.core

import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/** Native Gemini lane. All three native personas inherit one shared Gemini credential. */
class GeminiNativeAgentClient(private val credentials: CredentialStore) {
    suspend fun send(persona: String, systemPrompt: String, history: List<Pair<String, String>>, userText: String): Result<String> =
        request(persona, systemPrompt, history, userText, null)

    suspend fun sendVision(persona: String, systemPrompt: String, history: List<Pair<String, String>>, userText: String, imageBytes: ByteArray?): Result<String> =
        request(persona, systemPrompt, history, userText, imageBytes)

    private suspend fun request(persona: String, systemPrompt: String, history: List<Pair<String, String>>, userText: String, imageBytes: ByteArray?): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val personaConfig = PersonaConfig(persona, persona, systemPrompt, Provider.GEMINI, "")
            val resolution = CredentialResolver(credentials).resolve(personaConfig)
            val resolved = resolution as? Resolution.Resolved ?: error("Shared Gemini API key is not connected")
            val meta = credentials.meta(resolved.credentialId)
            val model = meta?.modelId?.trim().orEmpty().ifBlank { "gemini-3.5-flash-lite" }
            require(Regex("^[A-Za-z0-9._-]+$").matches(model)) { "Invalid Gemini model ID '$model'" }
            val contents = JSONArray()
            history.forEach { (role, text) ->
                contents.put(JSONObject().put("role", if (role == "assistant") "model" else "user").put("parts", JSONArray().put(JSONObject().put("text", text))))
            }
            val parts = JSONArray().put(JSONObject().put("text", userText))
            imageBytes?.let { bytes ->
                parts.put(JSONObject().put("inline_data", JSONObject().put("mime_type", "image/jpeg").put("data", Base64.encodeToString(bytes, Base64.NO_WRAP))))
            }
            contents.put(JSONObject().put("role", "user").put("parts", parts))
            val body = JSONObject()
                .put("system_instruction", JSONObject().put("parts", JSONArray().put(JSONObject().put("text", systemPrompt))))
                .put("contents", contents)
                .put("generationConfig", JSONObject().put("temperature", 0.35).put("maxOutputTokens", 1200))
            val connection = (URL("https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=${resolved.secret.reveal()}").openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 20_000
                readTimeout = 60_000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
            }
            connection.outputStream.use { it.write(body.toString().toByteArray()) }
            val code = connection.responseCode
            val responseText = (if (code in 200..299) connection.inputStream else connection.errorStream).bufferedReader().use { it.readText() }
            if (code !in 200..299) {
                val apiMessage = runCatching { JSONObject(responseText).optJSONArray("error")?.toString() }.getOrNull().orEmpty()
                error("Gemini $code for model '$model'${if (apiMessage.isNotBlank()) ": $apiMessage" else ""}")
            }
            JSONObject(responseText).optJSONArray("candidates")?.optJSONObject(0)?.optJSONObject("content")?.optJSONArray("parts")?.optJSONObject(0)?.optString("text")
                ?.takeIf { it.isNotBlank() } ?: error("Gemini model '$model' returned no text")
        }
    }
}
