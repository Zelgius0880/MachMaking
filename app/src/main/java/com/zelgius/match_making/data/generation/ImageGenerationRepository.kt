package com.zelgius.match_making.data.generation

import com.team.timmy.api.aihorde.model.GenerateCheckResponse
import com.team.timmy.data.generation.model.GenerationStatus
import com.zelgius.match_making.data.aihorde.AiHordeApiService
import com.zelgius.match_making.data.aihorde.Config
import com.zelgius.match_making.data.aihorde.model.ImageGenerationPayload
import javax.inject.Inject

class ImageGenerationRepository @Inject constructor(
    private val aiHordeApiService: AiHordeApiService,
) {
    suspend fun generateImage(prompt: String): String {
        val response = aiHordeApiService.postGenerateAsync(
            apiKey = Config.AIHORDE_API_KEY,
            generationInput = ImageGenerationPayload.default.copy(prompt = prompt)
        )
        return response.id
    }

    suspend fun checkGeneration(id: String): GenerationStatus {
        val response = aiHordeApiService.getRequestCheck(id)
        return response.toModel()
    }

    suspend fun statusGeneration(id: String): String {
        val response = aiHordeApiService.getRequestStatus(id)
            .generations.first()
        return response.img
    }

}

fun GenerateCheckResponse.toModel() = GenerationStatus(
    status = when {
        done -> GenerationStatus.Status.Done
        faulted -> GenerationStatus.Status.Faulted
        waiting > 0 -> GenerationStatus.Status.Waiting
        processing > 0 -> GenerationStatus.Status.Processing
        restarted > 0 -> GenerationStatus.Status.Waiting
        finished > 0 -> GenerationStatus.Status.Finished
        else -> GenerationStatus.Status.Waiting
    },
    waitingTime = waitTime,
    queuedPosition = queuePosition
)