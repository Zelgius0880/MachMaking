package com.zelgius.match_making.domain.generation

import android.content.Context
import android.os.Environment
import android.util.Log
import com.team.timmy.data.generation.model.GenerationStatus
import com.zelgius.match_making.data.generation.ImageGenerationRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.buffer
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import java.io.File
import javax.inject.Inject
import kotlin.math.max

class AvatarGenerationService @Inject constructor(
    @param:ApplicationContext private val context: Context,
    private val generationRepository: ImageGenerationRepository,
    private val httpClient: OkHttpClient,
) {
    private val coroutineScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private val _generationFlow = MutableSharedFlow<GenerationResult>(replay = 1)
    val generationFlow = _generationFlow.asSharedFlow()

    private val _generationProgress = MutableSharedFlow<Pair<String, Float?>>(replay = 1)

    //val generationProgress = _generationProgress.asSharedFlow()
    val generationProgress = flow {
        generationFlow.collect {
            Log.d("generationProgress", "$it")
            emit(
                when (it) {
                    is GenerationResult.Done -> it.request.name to null as Float?
                    is GenerationResult.Error -> it.request.name to null
                    is GenerationResult.Working -> it.request.name to if (it.waitingTime == 0) -1f
                    else (1 - (it.waitingTime.toFloat() / it.initialWaitingTime.toFloat()).coerceIn(
                        0f,
                        1f
                    )).takeIf { f -> !f.isNaN() }

                })
        }
    }

    private val queue = Channel<RunningJob>(Channel.UNLIMITED)

    init {
        coroutineScope.launch(Dispatchers.IO) {
            queue.receiveAsFlow().collect {
                it()
            }
        }

        coroutineScope.launch {
            generationFlow.collect {
                _generationProgress.emit(
                    when (it) {
                        is GenerationResult.Done -> it.request.name to null as Float?
                        is GenerationResult.Error -> it.request.name to null
                        is GenerationResult.Working -> it.request.name to if (it.waitingTime == 0) -1f
                        else (1 - (it.waitingTime.toFloat() / it.initialWaitingTime.toFloat()).coerceIn(
                            0f,
                            1f
                        )).takeIf { f -> !f.isNaN() }

                    })
            }
        }
    }

    fun generate(request: GenerationRequest) {
        val job = RunningJob {
            try {
                _generationFlow.emit(GenerationResult.Working(request))
                val id = generationRepository.generateImage(
                    "A cute smiling ${
                        when (request.animal) {
                            Avatar.Racoon -> "racoon"
                            Avatar.Cat -> "cat"
                            Avatar.Dog -> "dog"
                            Avatar.Capybara -> "capybara"
                            Avatar.Mouse -> "mouse"
                            Avatar.Bird -> "bird"
                            Avatar.RedPanda -> "lesser panda"
                            Avatar.Otter -> "otter"
                            Avatar.Fox -> "fox"
                            Avatar.Panda -> "panda"
                        }
                    } playing badminton"
                )

                var status = generationRepository.checkGeneration(id)
                val initial = GenerationResult.Working(
                    request = request,
                    queuedPosition = status.queuedPosition,
                    waitingTime = status.waitingTime,
                    initialQueuePosition = status.queuedPosition,
                    initialWaitingTime = status.waitingTime
                )
                _generationFlow.emit(initial)
                var event = initial

                while (status.status != GenerationStatus.Status.Finished
                    && status.status != GenerationStatus.Status.Done
                    && status.status != GenerationStatus.Status.Faulted
                ) {
                    event = event.copy(
                        queuedPosition = status.queuedPosition,
                        waitingTime = status.waitingTime,
                        initialQueuePosition = max(
                            event.initialQueuePosition,
                            event.queuedPosition
                        ),
                        initialWaitingTime = max(
                            event.initialWaitingTime,
                            status.waitingTime
                        )
                    )

                    _generationFlow.emit(event)

                    delay(2000)
                    status = generationRepository.checkGeneration(id)
                }

                if (status.status == GenerationStatus.Status.Faulted) {
                    _generationFlow.emit(
                        GenerationResult.Error(request, Throwable("Generation failed"))
                    )
                }

                val result = generationRepository.statusGeneration(id)

                val resultImage = httpClient.newCall(
                    okhttp3.Request.Builder()
                        .url(result)
                        .build()
                ).execute()

                resultImage.body?.bytes()?.let {
                    val file = File(
                        context.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
                        "${request.name}.png"
                    )
                    file.writeBytes(it)
                    _generationFlow.emit(GenerationResult.Done(request))
                } ?: run {
                    _generationFlow.emit(
                        GenerationResult.Error(request, Exception("Generation failed"))
                    )
                }

            } catch (e: Exception) {
                _generationFlow.emit(GenerationResult.Error(request, e))
            }
        }
        synchronized(queue) {
            queue.trySend(job)
        }
    }
}

class RunningJob(
    val block: suspend () -> Unit,
) {
    suspend operator fun invoke() {
        block()
    }
}

data class GenerationRequest(
    val animal: Avatar,
    val name: String,
)

sealed interface GenerationResult {
    data class Working(
        val request: GenerationRequest,
        val queuedPosition: Int = 0,
        val waitingTime: Int = 0,
        val initialQueuePosition: Int = 0,
        val initialWaitingTime: Int = 0
    ) : GenerationResult

    data class Done(val request: GenerationRequest) : GenerationResult
    data class Error(val request: GenerationRequest, val error: Throwable) : GenerationResult
}


enum class Avatar {
    Bird,
    Capybara,
    Cat,
    Dog,
    Fox,
    Mouse,
    Otter,
    Panda,
    Racoon,
    RedPanda,
}