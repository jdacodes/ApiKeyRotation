package com.jdacodes.apikeyrotation

import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.Protocol
import okhttp3.Response
import okhttp3.ResponseBody.Companion.toResponseBody

//class ApiKeyInterceptor(
//    private val keyProvider: ApiKeyProvider
//) : Interceptor {
//
//    override fun intercept(chain: Interceptor.Chain): Response {
//        val request = chain.request()
//        val apiKey = runBlocking { keyProvider.getApiKey() }
//
//        val newRequest = request.newBuilder()
//            .addHeader("Authorization", "Bearer $apiKey")
//            .build()
//
//        val response = chain.proceed(newRequest)
//
//        if (response.code == 401) {
//            response.close()
//            val refreshedKey = runBlocking { keyProvider.getApiKey() }
//            val retry = request.newBuilder()
//                .addHeader("Authorization", "Bearer $refreshedKey")
//                .build()
//            return chain.proceed(retry)
//        }
//
//        return response
//    }
//}

class ApiKeyInterceptor(
    private val keyProvider: ApiKeyProvider
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        var request = chain.request()
        var apiKey = runBlocking { keyProvider.getApiKey() }

        request = request.newBuilder()
            .addHeader("Authorization", "Bearer $apiKey")
            .build()

        var response = chain.proceed(request)

        // 🔁 If the key is expired, refresh and retry once
        if (response.code == 401) {
            response.close()

            val newKey = runBlocking { keyProvider.refreshApiKey() }

            val retryRequest = request.newBuilder()
                .removeHeader("Authorization")
                .addHeader("Authorization", "Bearer $newKey")
                .build()

            response = chain.proceed(retryRequest)
        }

        return response
    }
}


class MockAuthInterceptor : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val url = request.url.encodedPath
        val currentHeader = request.header("Authorization") ?: ""

        // 🧠 Simulate the /auth/token endpoint
        if (url.endsWith("/auth/token")) {
            val newKey = "temp_api_key_${System.currentTimeMillis()}"
            val mockJson = """
                {
                  "apiKey": "$newKey",
                  "expiresIn": 60
                }
            """.trimIndent()

            return Response.Builder()
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .code(200)
                .message("OK")
                .body(mockJson.toResponseBody("application/json".toMediaType()))
                .build()
        }

        // 🔒 Simulate expired key behavior
        if (currentHeader.contains("expired", ignoreCase = true)) {
            val mockError = """
                {
                  "error": "unauthorized",
                  "message": "API key expired"
                }
            """.trimIndent()

            return Response.Builder()
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .code(401)
                .message("Unauthorized")
                .body(mockError.toResponseBody("application/json".toMediaType()))
                .build()
        }

        // ✅ Normal successful request
        val mockResponse = """{"message": "Request successful with $currentHeader"}"""
        return Response.Builder()
            .request(request)
            .protocol(Protocol.HTTP_1_1)
            .code(200)
            .message("OK")
            .body(mockResponse.toResponseBody("application/json".toMediaType()))
            .build()
    }
}


