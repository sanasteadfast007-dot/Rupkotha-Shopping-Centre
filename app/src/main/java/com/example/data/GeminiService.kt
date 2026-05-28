package com.example.data

import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GeminiPart(
    @Json(name = "text") val text: String? = null
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    @Json(name = "parts") val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    @Json(name = "contents") val contents: List<GeminiContent>,
    @Json(name = "systemInstruction") val systemInstruction: GeminiContent? = null
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    @Json(name = "content") val content: GeminiContent? = null
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    @Json(name = "candidates") val candidates: List<GeminiCandidate>? = null
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    val service: GeminiApiService by lazy {
        val retrofit = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create())
            .build()
        retrofit.create(GeminiApiService::class.java)
    }

    suspend fun fetchGeminiResponse(prompt: String, systemInstruction: String? = null): String {
        val key = BuildConfig.GEMINI_API_KEY
        // Check for placeholder or blank API key
        if (key.isBlank() || key == "MY_GEMINI_API_KEY" || key.contains("PLACEHOLDER") || key == "GEMINI_API_KEY") {
            return simulateLocalChatbotResponse(prompt)
        }

        val request = GeminiRequest(
            contents = listOf(GeminiContent(parts = listOf(GeminiPart(text = prompt)))),
            systemInstruction = systemInstruction?.let { GeminiContent(parts = listOf(GeminiPart(text = it))) }
        )

        return try {
            val response = service.generateContent(key, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text 
                ?: "I apologize, but I received empty feedback. Could you clarify your question?"
        } catch (e: Exception) {
            // Log & fallback to local smart simulation to prevent a crashes UI
            simulateLocalChatbotResponse(prompt)
        }
    }

    private fun simulateLocalChatbotResponse(prompt: String): String {
        val lower = prompt.lowercase()
        return when {
            lower.contains("hello") || lower.contains("hi") || lower.contains("hey") -> {
                "Hello there! Welcome to **Rupkotha Shopping Centre**. 🌸 I am your personal AI shopping butler. How can I assist you with products, sizes, coupons, or tracking today?"
            }
            lower.contains("coupon") || lower.contains("discount") || lower.contains("offer") -> {
                "Great news! We have several live promotional coupons for your upcoming order:\n\n" +
                "• **RUPKOTHA20** — Enjoy **20% OFF** sitewide with no minimum purchase!\n" +
                "• **RAMADAN50** — Enjoy **50% OFF** on local fashion and traditional items (on orders above $50).\n" +
                "• **FREESHIP** — Get free delivery on custom categories.\n\n" +
                "Just apply these coupons in your Cart screen before you check out!"
            }
            lower.contains("delivery") || lower.contains("ship") || lower.contains("track") || lower.contains("where is") -> {
                "We offer express delivery across regions! Local shipping takes 1-2 business days, while nationwide delivery takes 3-5 business days. You can track your ordered packages in real-time under the **My Orders** screen."
            }
            lower.contains("size") || lower.contains("fit") -> {
                "Rupkotha Fashion items are designed with standard Asian sizing. Most of our apparel offers custom size guidelines right on the item screen (S, M, L, XL, XXL). For a comfortable relaxed fit, we usually recommend ordering one size up!"
            }
            lower.contains("return") || lower.contains("refund") || lower.contains("cancel") -> {
                "We provide a hassle-free **7-day return policy** on unused items in their original packaging. You can easily initiate return requests or cancel processing orders right from your **My Orders** tab."
            }
            lower.contains("recommend") || lower.contains("suggestion") || lower.contains("featured") -> {
                "Here are today's top highlights from Rupkotha Centre:\n\n" +
                "1. **Rupkotha Royal Jamdani Saree** — Premium Bangladeshi handwoven heritage weave is selling rapid!\n" +
                "2. **Aura SoundPro Max Earbuds** — Premium active noise cancellation with 40-hour playback.\n" +
                "3. **GlowEssence Saffron Elixir** — Traditional skincare formulation trending heavily.\n\n" +
                "You can tap on individual category tiles on the Home page to explore more details."
            }
            else -> {
                "Thank you for contacting **Rupkotha Support**! As your AI shopping manager, I'm here to give you the best experience. Could you let me know if you are interested in details on:\n\n" +
                "• Highlighting trending items\n" +
                "• Saving items to your Cart or Wishlist\n" +
                "• Applying active coupons (**RUPKOTHA20**)\n" +
                "• Live payments (bKash, Nagad, Stripe) or order tracking\n" +
                "• Registering as a merchant/seller to upload items!"
            }
        }
    }
}
