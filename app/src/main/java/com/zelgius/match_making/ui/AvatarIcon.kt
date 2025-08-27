package com.zelgius.match_making.ui

import android.content.Context
import android.os.Environment
import android.util.Log
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.AccountCircle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.zelgius.match_making.domain.generation.AvatarGenerationService
import com.zelgius.match_making.domain.generation.GenerationResult
import com.zelgius.match_making.data.repository.model.Player
import com.zelgius.match_making.ui.theme.MatchMakingTheme
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable.key
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject


@Composable
fun AvatarIcon(
    player: Player,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    border: Dp = 2.dp,
) {
    AvatarIcon(
        player = player,
        modifier = modifier,
        size = size,
        border = border,
        viewModel = hiltViewModel<AvatarIconViewModel, AvatarIconViewModel.Factory>(
            key = player.id.toString(),
            creationCallback = { factory ->
                factory.create(player)
            },
        )
    )
}

@Composable
private fun AvatarIcon(
    player: Player,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    border: Dp = 2.dp,
    viewModel: AvatarIconViewModel
) {
    val request by viewModel.imageRequest.collectAsState()
    val progress by viewModel.imageProgress.collectAsState(null)

    AvatarIconImpl(
        imageRequest = request,
        modifier = modifier,
        size = size,
        border = border,
        progress = progress,
    )
}

@Composable
private fun AvatarIconImpl(
    imageRequest: ImageRequest?,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    border: Dp = 2.dp,
    progress: Float? = null,
) {
    val animateProgress by animateFloatAsState(progress ?: 0f)

    val showProgress by remember {
        derivedStateOf { progress != null }
    }

    var isError by remember { mutableStateOf(imageRequest == null) }

    LaunchedEffect(imageRequest) {
        isError = imageRequest == null
    }


    val background = MaterialTheme.colorScheme.primary
    val modifier = modifier
        .size(size)
        .clip(CircleShape)
        .border(
            border,
            brush = Brush.radialGradient(
                listOf(
                    background,
                    background,
                    background,
                    background,
                    background,
                    background,
                    Color.Transparent
                ),
            ),
            shape = CircleShape
        )
        .padding(border)
        .clip(CircleShape)
        .background(background)
    Box {
        if (!isError) {
            AsyncImage(
                model = imageRequest,
                onError = { isError = true },
                contentDescription = "profile",
                modifier = modifier,
                contentScale = ContentScale.Fit,
            )
        } else {
            Image(
                Icons.TwoTone.AccountCircle,
                contentDescription = "profile",
                modifier = modifier,
            )
        }

        AnimatedVisibility(
            visible = showProgress,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            if (progress == null) return@AnimatedVisibility
            if (progress <= 0f)
                CircularProgressIndicator(
                    modifier = Modifier
                        .size(size)
                        .padding(border),
                    strokeWidth = border,
                    color = MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                )
            else
                CircularProgressIndicator(
                    modifier = Modifier
                        .size(size)
                        .padding(border),
                    progress = { animateProgress },
                    strokeWidth = border,
                    color = MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f),
                )
        }

    }
}

@Preview
@Composable
fun AvatarIconPreview() {
    MatchMakingTheme {
        AvatarIconImpl(imageRequest = null, progress = 0.75f)
    }
}

@HiltViewModel(assistedFactory = AvatarIconViewModel.Factory::class)
class AvatarIconViewModel @AssistedInject constructor(
    @param:ApplicationContext private val context: Context,
    private val avatarGenerationService: AvatarGenerationService,
    @Assisted private val player: Player
) : ViewModel() {
    private val _imageRequest = MutableStateFlow<ImageRequest?>(null)
    val imageRequest = _imageRequest.asStateFlow()

    val imageProgress: Flow<Float?> =
        avatarGenerationService.generationProgress
            .filter { (name, progress) ->
                Log.d("AvatarIconViewModel", "$name")
                name == "${player.id}"
            }.map { (name, progress) ->
                Log.d("AvatarIconViewModel", "$name")
                progress
            }

    //.stateIn(viewModelScope, started = SharingStarted.Eagerly, initialValue = null)

    private var job: Job? = null

    init {
        job?.cancel()
        _imageRequest.value = buildImageRequest(player)

        job = viewModelScope.launch {
            avatarGenerationService.generationFlow.filter { it is GenerationResult.Done && it.request.name == "${player.id}" }
                .collect {
                    _imageRequest.value = buildImageRequest(player)
                }
        }

        viewModelScope.launch(Dispatchers.Default) {
            imageProgress.collect {
                Log.d("AvatarIconViewModel", "$it")
            }
        }
    }

    private fun buildImageRequest(player: Player): ImageRequest? {
        val image = File(
            context.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
            "${player.id}.png"
        )
        return ImageRequest.Builder(context)
            .data(image)
            .diskCacheKey(image.path)
            .memoryCacheKey(image.path)
            .crossfade(true)
            .build()
    }

    @AssistedFactory
    interface Factory {
        fun create(player: Player): AvatarIconViewModel
    }

}
