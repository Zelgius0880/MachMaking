package com.zelgius.match_making.data.aihorde

import com.zelgius.match_making.data.aihorde.model.GenerateAsyncResponse
import com.team.timmy.api.aihorde.model.GenerateCheckResponse
import com.team.timmy.api.aihorde.model.GenerateStatusResponse
import com.zelgius.match_making.data.aihorde.model.ImageGenerationPayload
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Path

interface AiHordeApiService {

    @GET("generate/status/{id}")
    @Headers("Content-Type: application/json")
    suspend fun getRequestStatus(
        @Path("id") id: String,
    ): GenerateStatusResponse

    @GET("generate/check/{id}")
    @Headers("Content-Type: application/json")
    suspend fun getRequestCheck(
        @Path("id") id: String,
    ): GenerateCheckResponse

    @POST("generate/async")
    @Headers("Content-Type: application/json")
    suspend fun postGenerateAsync(
        @Body generationInput: ImageGenerationPayload,
        @Header("X-Fields") xFields: String? = null,
        @Header("apikey") apiKey: String
    ): GenerateAsyncResponse
}