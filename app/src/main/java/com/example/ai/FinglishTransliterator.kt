package com.example.ai

import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import okhttp3.Call
import okhttp3.Callback
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import org.json.JSONArray
import org.json.JSONObject

private const val WORKER_ENDPOINT =
    "https://snowy-union-9903.mirzaeimmd6.workers.dev/v1beta/models/gemini-3.5-flash-lite:generateContent"

private const val SYSTEM_INSTRUCTION =
    "You are a strict Persian-to-Finglish (Pinglish) transliterator. Convert Persian to natural readable Finglish (e.g. 'خسته نباشید' -> 'Khaste nabashid'). If input is another language, mentally translate to spoken Persian first, then output ONLY Finglish. Preserve line breaks. Output ONLY the final Finglish text."

private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()

/**
 * Sends transliteration requests directly to the Cloudflare Worker Gemini proxy.
 */
class FinglishTransliterator(
    private val httpClient: OkHttpClient = defaultHttpClient(),
) {

    suspend fun transliterate(userInput: String): String = withContext(Dispatchers.IO) {
        val payload = JSONObject().apply {
            put(
                "systemInstruction",
                JSONObject().put(
                    "parts",
                    JSONArray().put(JSONObject().put("text", SYSTEM_INSTRUCTION))
                )
            )
            put(
                "contents",
                JSONArray().put(
                    JSONObject().put(
                        "parts",
                        JSONArray().put(JSONObject().put("text", userInput))
                    )
                )
            )
        }

        val request = Request.Builder()
            .url(WORKER_ENDPOINT)
            .header("Content-Type", "application/json")
            .post(payload.toString().toRequestBody(JSON_MEDIA_TYPE))
            .build()

        val responseBody = executeCancellable(request)
        extractFinglishText(responseBody)
    }

    private suspend fun executeCancellable(request: Request): String =
        suspendCancellableCoroutine { continuation ->
            val call = httpClient.newCall(request)
            continuation.invokeOnCancellation { call.cancel() }

            call.enqueue(object : Callback {
                override fun onFailure(call: Call, e: IOException) {
                    if (!continuation.isActive) return
                    continuation.resumeWithException(e)
                }

                override fun onResponse(call: Call, response: Response) {
                    response.use { res ->
                        val bodyString = res.body?.string().orEmpty()
                        if (!continuation.isActive) return

                        if (!res.isSuccessful) {
                            val serverMessage = extractErrorMessage(bodyString)
                            val detail = serverMessage ?: "HTTP ${res.code}"
                            continuation.resumeWithException(IOException(detail))
                            return
                        }

                        continuation.resume(bodyString)
                    }
                }
            })
        }

    private fun extractFinglishText(responseJson: String): String {
        val data = JSONObject(responseJson)
        val candidates = data.optJSONArray("candidates") ?: return ""
        val firstCandidate = candidates.optJSONObject(0) ?: return ""
        val content = firstCandidate.optJSONObject("content") ?: return ""
        val parts = content.optJSONArray("parts") ?: return ""
        val firstPart = parts.optJSONObject(0) ?: return ""
        return firstPart.optString("text", "").trim()
    }

    private fun extractErrorMessage(responseBody: String): String? {
        if (responseBody.isBlank()) return null
        return try {
            val json = JSONObject(responseBody)
            json.optJSONObject("error")?.optString("message")?.takeIf { it.isNotBlank() }
                ?: json.optString("message").takeIf { it.isNotBlank() }
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        private fun defaultHttpClient(): OkHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .readTimeout(35, TimeUnit.SECONDS)
            .build()
    }
}
