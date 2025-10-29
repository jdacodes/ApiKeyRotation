package com.jdacodes.apikeyrotation

class ApiKeyProvider(
    private val authApi: AuthApi,
    private val storage: SecureStorage
) {

    suspend fun getApiKey(): String {
        return storage.getApiKey() ?: refreshApiKey()
    }

    suspend fun refreshApiKey(): String {
        val tokenResponse = authApi.getApiKey()
        storage.saveApiKey(tokenResponse.apiKey)
        return tokenResponse.apiKey
    }
}