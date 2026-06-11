package com.example.network

import com.example.BuildConfig
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// --- JSON Classes for Moshi ---
@JsonClass(generateAdapter = true)
data class GeminiRequest(
    val contents: List<Content>,
    val systemInstruction: Content? = null,
    val generationConfig: GenerationConfig? = null
)

@JsonClass(generateAdapter = true)
data class Content(
    val parts: List<Part>
)

@JsonClass(generateAdapter = true)
data class Part(
    val text: String
)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
    val temperature: Double? = null,
    val maxOutputTokens: Int? = null,
    val responseMimeType: String? = null
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    val candidates: List<Candidate>?
)

@JsonClass(generateAdapter = true)
data class Candidate(
    val content: Content?
)

// --- Retrofit Endpoint Interface ---
interface GeminiApiEndpoint {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

// --- Singleton Client ---
object GeminiClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(MoshiConverterFactory.create(moshi))
        .build()

    private val service: GeminiApiEndpoint by lazy {
        retrofit.create(GeminiApiEndpoint::class.java)
    }

    suspend fun generateNewsScript(
        topic: String,
        category: String,
        language: String,
        extraDirectives: String
    ): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            return "Error: Please enter your real Gemini API key in the AI Studio Secrets panel. This is currently using the mock placeholder key."
        }

        val prompt = """
            Write a professional, highly engaging breaking news anchors script based on the following:
            Topic: $topic
            Category/Vibe: $category
            Language of Script: $language
            Extra Requirements: $extraDirectives
            
            Deliver a highly authentic broadcast speech script. Use professional reporter headers like:
            "[INTRO BANNER: BREAKING NEWS / SANSANI KHABAR]", "[ANCHOR 1]", "[REPORTER ON THE GROUND]", etc.
            Make it highly realistic, complete with voice suggestions (e.g. [in a dynamic, urgent tone]).
            Write the output directly in the script language chosen ($language). If $language is Hindi, use Hindi Devanagari script for the narrative to give it full authenticity! If Hinglish, write in conversational romanized Hindi!
        """.trimIndent()

        val systemInstruction = """
            You are an elite chief script editor at Bharat News Studio, the most prestigious news network.
            Your job is to write compelling, dynamic, and dramatic broadcasting scripts that hold maximum retention. 
            Do NOT include conversational preambles or post-scripts like "Here is your script." Output ONLY the raw broadcast script itself.
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(Content(parts = listOf(Part(text = prompt)))),
            systemInstruction = Content(parts = listOf(Part(text = systemInstruction))),
            generationConfig = GenerationConfig(temperature = 0.85)
        )

        return try {
            val response = service.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "No script text was generated. Check your prompt or configuration."
        } catch (e: Exception) {
            "System Error: ${e.localizedMessage ?: e.message ?: "Unknown Connection Error"}. Please ensure you have configured your internet connections and API key in AI Studio."
        }
    }
}
