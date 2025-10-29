package com.jdacodes.apikeyrotation

import retrofit2.Retrofit

class MainRepository(
    private val secureStorage: SecureStorage,
    private val retrofit: Retrofit
) {
    private val authApi = retrofit.create(AuthApi::class.java)

    suspend fun fetchAndStoreApiKey(): String {
        // 1. Fetch from mock backend (via MockAuthInterceptor)
        val tokenResponse = authApi.getApiKey()
        val newKey = tokenResponse.apiKey

        // 2. Save to encrypted datastore
        secureStorage.saveApiKey(newKey)

        // 3. Return plain (un-encrypted) key for UI
        return newKey
    }

    suspend fun getStoredApiKey(): String? {
        // Decrypt and return from Tink + DataStore
        return secureStorage.getApiKey()
    }
}
