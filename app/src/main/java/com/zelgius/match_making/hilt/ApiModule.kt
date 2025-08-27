package com.zelgius.match_making.hilt

import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.zelgius.match_making.BuildConfig
import com.zelgius.match_making.data.aihorde.AiHordeApiService
import com.zelgius.match_making.data.aihorde.Config
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import javax.inject.Singleton
import kotlin.time.Duration.Companion.seconds
import kotlin.time.toJavaDuration

@Module
@InstallIn(SingletonComponent::class)
class ApiModule {
    @Singleton
    @Provides
    fun json() : Json =  Json {
        ignoreUnknownKeys = true // Good practice: API might add new fields
        isLenient = true         // Allows for more flexible parsing if needed
        prettyPrint = false      // Keep it false for production, true for debugging
        coerceInputValues = true // If a default value exists for a property, use it if the JSON key is missing or null
    }

    @Singleton
    @Provides
    fun okHttpClient() : OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) {
                HttpLoggingInterceptor.Level.BODY
            } else {
                HttpLoggingInterceptor.Level.NONE
            }
        }

        return OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .readTimeout(5.seconds.toJavaDuration())
            .connectTimeout(5.seconds.toJavaDuration())
            .build()
    }



    @Singleton
    @Provides
    fun aiHordeApiService(okHttpClient: OkHttpClient, json: Json): AiHordeApiService =
        Retrofit.Builder()
            .baseUrl(Config.AIHORDE_BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(AiHordeApiService::class.java)

}