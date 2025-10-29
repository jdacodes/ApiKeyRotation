package com.jdacodes.apikeyrotation

import android.content.Context
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

//fun provideRetrofit(context: Context): Retrofit {
//    val authApi = Retrofit.Builder()
//        .baseUrl("https://yourbackend.com/")
//        .addConverterFactory(GsonConverterFactory.create())
//        .build()
//        .create(AuthApi::class.java)
//
//    val keyProvider = ApiKeyProvider(authApi, SecureStorage(context))
//    val client = OkHttpClient.Builder()
//        .addInterceptor(ApiKeyInterceptor(keyProvider))
//        .build()
//
//    return Retrofit.Builder()
//        .baseUrl("https://yourbackend.com/")
//        .client(client)
//        .addConverterFactory(GsonConverterFactory.create())
//        .build()
//}

//fun provideRetrofit(context: Context, secureStorage: SecureStorage): Retrofit {
//    // We'll create the Retrofit *after* the interceptors are ready
//
//    // Temporary placeholder; we’ll assign later
//    lateinit var keyProvider: ApiKeyProvider
//
//    // OkHttpClient with interceptors (we’ll inject keyProvider later)
//    val clientBuilder = OkHttpClient.Builder()
//
//    // Create Retrofit for AuthApi using the same client (will add interceptors after keyProvider is ready)
//    val retrofitForAuth = Retrofit.Builder()
//        .baseUrl("https://mockapi.local/") // same base URL as the mock
//        .addConverterFactory(GsonConverterFactory.create())
//        .client(clientBuilder.build())
//        .build()
//
//    // Create AuthApi instance that makes real network calls (intercepted by MockAuthInterceptor)
//    val authApi = retrofitForAuth.create(AuthApi::class.java)
//
//    // Now create the key provider
//    keyProvider = ApiKeyProvider(authApi, secureStorage)
//
//    // Now add both interceptors to the client (keyProvider is initialized now)
//    val client = OkHttpClient.Builder()
//        .addInterceptor(ApiKeyInterceptor(keyProvider))   // adds Authorization header + retry
//        .addInterceptor(MockAuthInterceptor(keyProvider)) // simulates backend token + mock responses
//        .build()
//
//    // Build final Retrofit instance with both interceptors
//    return Retrofit.Builder()
//        .baseUrl("https://mockapi.local/")
//        .client(client)
//        .addConverterFactory(GsonConverterFactory.create())
//        .build()
//}


fun provideRetrofit(context: Context, secureStorage: SecureStorage): Retrofit {
    // Step 1. Create AuthApi Retrofit (intercepted by MockAuthInterceptor)
    val mockClient = OkHttpClient.Builder()
        .addInterceptor(MockAuthInterceptor()) // Simulate backend
        .build()

    val authRetrofit = Retrofit.Builder()
        .baseUrl("https://mockapi.local/")
        .client(mockClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val authApi = authRetrofit.create(AuthApi::class.java)

    // Step 2. Create ApiKeyProvider that fetches from AuthApi + stores in SecureStorage
    val keyProvider = ApiKeyProvider(authApi, secureStorage)

    // Step 3. Create main client with ApiKeyInterceptor (injects key)
    val client = OkHttpClient.Builder()
        .addInterceptor(ApiKeyInterceptor(keyProvider))
        .addInterceptor(MockAuthInterceptor()) // same mock handles other endpoints
        .build()

    // Step 4. Create main Retrofit instance
    return Retrofit.Builder()
        .baseUrl("https://mockapi.local/")
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
}



