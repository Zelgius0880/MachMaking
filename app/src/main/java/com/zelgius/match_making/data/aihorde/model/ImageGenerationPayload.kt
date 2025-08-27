package com.zelgius.match_making.data.aihorde.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ImageGenerationPayload(
    val prompt: String,
    val params: ImageGenerationParams,
    @SerialName("allow_downgrade") val allowDowngrade: Boolean,
    val nsfw: Boolean,
    @SerialName("censor_nsfw") val censorNsfw: Boolean,
    @SerialName("trusted_workers") val trustedWorkers: Boolean,
    val models: List<String>,
    val r2: Boolean,
    @SerialName("replacement_filter") val replacementFilter: Boolean,
    @SerialName("worker_blacklist") val workerBlacklist: Boolean,
    val shared: Boolean,
    @SerialName("slow_workers") val slowWorkers: Boolean,
    @SerialName("dry_run") val dryRun: Boolean
) {
    companion object {
        val default = ImageGenerationPayload(
            prompt = "A cute smiling dog offering a gift",
            params = ImageGenerationParams(
                cfgScale = 2,
                seed = "",
                samplerName = "k_euler_a",
                height = 512,
                width = 512,
                postProcessing = emptyList(),
                steps = 8,
                tiling = false,
                karras = true,
                hiresFix = false,
                clipSkip = 1,
                n = 1,
                loras = listOf(
                    Lora(name = "246747", model = 1, clip = 1, isVersion = true)
                )
            ),
            allowDowngrade = true,
            nsfw = false,
            censorNsfw = true,
            trustedWorkers = true,
            models = listOf("AlbedoBase XL (SDXL)"),
            r2 = true,
            replacementFilter = true,
            workerBlacklist = false,
            shared = false,
            slowWorkers = true,
            dryRun = false
        )
    }
}

@Serializable
data class ImageGenerationParams(
    @SerialName("cfg_scale") val cfgScale: Int,
    val seed: String? = null,
    @SerialName("sampler_name") val samplerName: String,
    val height: Int,
    val width: Int,
    @SerialName("post_processing") val postProcessing: List<String> = emptyList(),
    val steps: Int,
    val tiling: Boolean,
    val karras: Boolean,
    @SerialName("hires_fix") val hiresFix: Boolean,
    @SerialName("clip_skip") val clipSkip: Int,
    val n: Int,
    val loras: List<Lora>
)

@Serializable
data class Lora(
    val name: String,
    val model: Int,
    val clip: Int,
    @SerialName("is_version") val isVersion: Boolean
)
