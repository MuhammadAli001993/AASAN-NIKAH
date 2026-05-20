package com.example.network

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

object GeminiApiClient {
    private const val MODEL = "gemini-3.5-flash"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/$MODEL:generateContent"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    // Gemini API Request Objects
    data class Content(val parts: List<Part>)
    data class Part(val text: String)
    data class GenerateRequest(val contents: List<Content>)

    @Suppress("UNCHECKED_CAST")
    suspend fun generateContent(prompt: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "API Key is missing. Please add GEMINI_API_KEY in the Secrets panel in AI Studio sidebar."
        }

        val requestObj = GenerateRequest(listOf(Content(listOf(Part(prompt)))))
        val jsonAdapter = moshi.adapter(GenerateRequest::class.java)
        val requestJson = jsonAdapter.toJson(requestObj)

        val mediaType = "application/json; charset=utf-8".toMediaType()
        val requestBody = requestJson.toRequestBody(mediaType)

        val request = Request.Builder()
            .url("$BASE_URL?key=$apiKey")
            .post(requestBody)
            .build()

        try {
            okHttpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errorBody = response.body?.string() ?: ""
                    Log.e("GeminiApiClient", "API Failure: ${response.code} $errorBody")
                    
                    if (response.code == 400 || response.code == 403) {
                        return@withContext "Incorrect API Key or security permission failure. Please double check your GEMINI_API_KEY settings."
                    }
                    return@withContext "Unable to reach your matrimony assistant. (HTTP Error ${response.code})"
                }

                val responseBody = response.body?.string() ?: return@withContext "No response from AI server."
                val rootJson = moshi.adapter(Map::class.java).fromJson(responseBody) as? Map<String, Any>
                val candidates = rootJson?.get("candidates") as? List<Map<String, Any>>
                val firstCandidate = candidates?.firstOrNull()
                val content = firstCandidate?.get("content") as? Map<String, Any>
                val parts = content?.get("parts") as? List<Map<String, Any>>
                val text = parts?.firstOrNull()?.get("text") as? String

                text ?: "No insight generated."
            }
        } catch (e: Exception) {
            Log.e("GeminiApiClient", "Exception during Gemini Call", e)
            "Error: ${e.localizedMessage ?: "Unable to establish network connection. Please try again."}"
        }
    }
}
