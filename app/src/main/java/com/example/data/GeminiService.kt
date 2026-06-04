package com.example.data

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.example.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GeminiPart(
    @Json(name = "text") val text: String
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    @Json(name = "parts") val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    @Json(name = "contents") val contents: List<GeminiContent>
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    @Json(name = "content") val content: GeminiContent?
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    @Json(name = "candidates") val candidates: List<GeminiCandidate>?
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object GeminiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    val service: GeminiApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
        retrofit.create(GeminiApiService::class.java)
    }

    suspend fun fetchExoticCareGuide(speciesName: String, petName: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext "API Configuration Notice: Enter your Gemini API Key in the AI Studio Secrets Panel to generate advanced, dynamic AI care reports.\n\nHere is a local care guide instead:\nEnsure proper thermoregulation (warm basking and cooling zones), stable relative humidity levels, clean dechlorinated water, and a scheduled nutritional balance suited for $speciesName."
        }

        val prompt = """
            You are the ultimate Exotic Pet Care AI. Provide a highly detailed, professional, and visually engaging care sheet for a $speciesName named '$petName'.
            Include sections for:
            1. Origin and Environmental Needs (Temperature basking/cooling gradient, humidity % range, lighting specs)
            2. Ideal Enclosure Habitat setup
            3. Detailed Dietary and Nutritional schedule (Feeder sizes, frequencies, mineral dusts)
            4. Fun Facts & Interactive Handability advice.
            Add positive encouragement and maintain a supportive tone. Use Markdown format with clear headings.
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(
                    parts = listOf(GeminiPart(text = prompt))
                )
            )
        )

        try {
            val response = service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "No advice text returned. Ensure connection stability and try requesting again."
        } catch (e: Exception) {
            "Care Assistant Offline: Could not retrieve report due to connection issues. Please check your network or API limits. Details: ${e.localizedMessage}"
        }
    }
}
