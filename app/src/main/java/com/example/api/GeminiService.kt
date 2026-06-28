package com.example.api

import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    val contents: List<Content>,
    val systemInstruction: Content? = null,
    val generationConfig: GenerationConfig? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    val role: String? = null,
    val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
    val text: String? = null
)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
    val responseFormat: ResponseFormat? = null,
    val temperature: Float? = null
)

@JsonClass(generateAdapter = true)
data class ResponseFormat(
    val text: ResponseFormatText? = null
)

@JsonClass(generateAdapter = true)
data class ResponseFormatText(
    val mimeType: String
)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(
    val candidates: List<Candidate>
)

@JsonClass(generateAdapter = true)
data class Candidate(
    val content: Content
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    // Moshi isn't required if we use kotlinx-serialization-converter, but our libs.versions.toml has Moshi and we have serialization. Wait, libs.versions.toml doesn't have kotlinx-serialization-converter?
    // Let me check if libs.retrofit.converter.serialization exists.
    // It is not in the build.gradle.kts. But libs.converter.moshi is. Let's use Moshi since it is available.
    
    private val moshi = Moshi.Builder()
        .add(KotlinJsonAdapterFactory())
        .build()

    val service: GeminiApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
        retrofit.create(GeminiApiService::class.java)
    }
}

suspend fun generateTutorResponse(
    history: List<Content>,
    systemInstructionText: String
): String? = withContext(Dispatchers.IO) {
    val apiKey = BuildConfig.GEMINI_API_KEY
    if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
        return@withContext "This is a simulated AI Tutor response because no API key is set. Great job! What is 3 * 3?"
    }

    val request = GenerateContentRequest(
        contents = history,
        systemInstruction = Content(role = "system", parts = listOf(Part(text = systemInstructionText))),
        generationConfig = GenerationConfig(
            temperature = 0.7f
        )
    )

    try {
        val response = RetrofitClient.service.generateContent(apiKey, request)
        response.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}

suspend fun generateQuiz(topic: String, age: Int, numQuestions: Int): String? = withContext(Dispatchers.IO) {
    val apiKey = BuildConfig.GEMINI_API_KEY
    if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
         // Return mock data for preview if no key is set
         return@withContext """
            [
              {
                "question": "What is 5 + 7?",
                "type": "MULTIPLE_CHOICE",
                "options": ["10", "11", "12", "13"],
                "correctAnswer": "12"
              },
              {
                "question": "Which planet is known as the Red Planet?",
                "type": "MULTIPLE_CHOICE",
                "options": ["Earth", "Mars", "Jupiter", "Saturn"],
                "correctAnswer": "Mars"
              },
              {
                "question": "What is the capital of France?",
                "type": "TEXT_INPUT",
                "options": [],
                "correctAnswer": "Paris"
              }
            ]
         """.trimIndent()
    }
    
    val prompt = "Generate $numQuestions educational questions for a $age year old child on the topic of $topic. " +
        "Include a mix of MULTIPLE_CHOICE and TEXT_INPUT questions. " +
        "Return the result strictly as a JSON array where each object has 'question' (string), 'type' (string, either 'MULTIPLE_CHOICE' or 'TEXT_INPUT'), 'options' (array of strings, exactly 4 for MULTIPLE_CHOICE, empty array for TEXT_INPUT), and 'correctAnswer' (string, matching one option exactly if MULTIPLE_CHOICE)."
        
    val request = GenerateContentRequest(
        contents = listOf(Content(parts = listOf(Part(text = prompt)))),
        generationConfig = GenerationConfig(
            responseFormat = ResponseFormat(text = ResponseFormatText(mimeType = "application/json")),
            temperature = 0.7f
        )
    )
    
    try {
        val response = RetrofitClient.service.generateContent(apiKey, request)
        response.candidates.firstOrNull()?.content?.parts?.firstOrNull()?.text
    } catch (e: Exception) {
        e.printStackTrace()
        null
    }
}
