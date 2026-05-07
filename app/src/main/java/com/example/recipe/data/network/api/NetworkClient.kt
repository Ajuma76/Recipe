package com.example.recipe.data.network.api

import com.example.recipe.BuildConfig
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

object NetworkClient {
    private const val BASE_URL = "https://api.spoonacular.com/"
    private const val TIMEOUT_SECONDS = 30L

    private val json = Json {
        ignoreUnknownKeys = true  // Spoonacular responses have many fields we don't map
        coerceInputValues = true  // Handles nulls in non-nullable fields gracefully
        isLenient = true
        explicitNulls = false

    }

    private val apiKeyInterceptor = Interceptor { chain ->
        val original = chain.request()
        val urlWithKey = original.url.newBuilder()
            .addQueryParameter("apiKey", BuildConfig.SPOONACULAR_API_KEY)
            .build()
        android.util.Log.d("NetworkClient", "Request URL: $urlWithKey")
        chain.proceed(original.newBuilder().url(urlWithKey).build())
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) {
            HttpLoggingInterceptor.Level.BODY
        } else {
            HttpLoggingInterceptor.Level.NONE
        }
    }

    private val htmlErrorInterceptor = Interceptor { chain ->
        val response = chain.proceed(chain.request())
        when {
            response.code == 401 -> {
                response.close()
                throw java.io.IOException("Spoonacular API key is invalid or unauthorized (401). Update your key in local.properties.")
            }
            response.code == 402 -> {
                response.close()
                throw java.io.IOException("Spoonacular daily quota exceeded (402). Wait 24hrs or upgrade your plan.")
            }
            response.header("Content-Type")?.contains("text/html") == true -> {
                response.close()
                throw java.io.IOException("Spoonacular returned an HTML error page. Check your API key and quota.")
            }
            else -> response
        }
    }


    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(apiKeyInterceptor)
            .addInterceptor(loggingInterceptor)
            .addInterceptor(htmlErrorInterceptor)
            .connectTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .writeTimeout(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            .build()
    }

    private val retrofit: Retrofit by lazy {
        val contentType = "application/json".toMediaType()
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory(contentType))
            .build()
    }

    fun create(): SpoonacularApiService =
        retrofit.create(SpoonacularApiService::class.java)
}