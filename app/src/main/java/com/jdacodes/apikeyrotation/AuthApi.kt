package com.jdacodes.apikeyrotation

import kotlinx.coroutines.delay
import retrofit2.http.POST

interface AuthApi {
    @POST("auth/token")
    suspend fun getApiKey(): TokenResponse
}
//class FakeAuthApi : AuthApi {
//    override suspend fun getApiKey(): TokenResponse {
//        // Simulate a network delay
//        delay(500)
//        // Generate a temporary API key with 1-minute expiry
//        val key = "temp_api_key_${System.currentTimeMillis()}"
//        return TokenResponse(apiKey = key, expiresIn = 60)
//    }
//}

data class TokenResponse(
    val apiKey: String,
    val expiresIn: Long // seconds
)
