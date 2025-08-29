package com.zelgius.match_making.ui.avatar

import android.content.Context
import android.os.Environment
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.AccountCircle
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import coil.compose.AsyncImage
import coil.compose.rememberAsyncImagePainter
import coil.request.ImageRequest
import com.zelgius.match_making.domain.generation.AvatarGenerationService
import com.zelgius.match_making.domain.generation.GenerationResult
import com.zelgius.match_making.data.repository.model.Player
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.io.File
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

object AvatarImageDefaults {
    val gradientColors: List<Color> = listOf(
        Color.Black,
        Color.Black,
        Color.Transparent,
    )
}
private const val imageAlpha: Float = 0.99f

@OptIn(ExperimentalUuidApi::class)
@Composable
fun AvatarIcon(
    player: Player,
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    border: Dp = 2.dp,
    key: String = remember {
        Uuid.random().toHexString()
    }
) {
    AvatarIcon(
        modifier = modifier,
        size = size,
        border = border,
        viewModel = hiltViewModel<AvatarIconViewModel, AvatarIconViewModel.Factory>(
            key = key,
            creationCallback = { factory ->
                factory.create(player)
            },
        )
    )
}


@Composable
private fun AvatarIcon(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp,
    border: Dp = 2.dp,
    viewModel: AvatarIconViewModel
) {
    val imageRequest by viewModel.imageRequest.collectAsState()
    val progress by viewModel.imageProgress.collectAsState(null)
    val showProgress by remember {
        derivedStateOf {
            progress != null
        }
    }

    val animateProgress by animateFloatAsState(progress ?: 0f)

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
            Icon(
                Icons.TwoTone.AccountCircle,
                contentDescription = "profile",
                modifier = modifier,
                tint = MaterialTheme.colorScheme.onPrimary,
            )
        }

        AnimatedVisibility(
            visible = showProgress,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            if (progress == null) return@AnimatedVisibility
            if ((progress?: -1f) <= 0f)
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

@OptIn(ExperimentalUuidApi::class)
@Composable
fun AvatarImage(
    player: Player,
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape,
    gradientColors: List<Color> = AvatarImageDefaults.gradientColors,
    key: String = remember {
        Uuid.random().toHexString()
    }
) {
    AvatarImage(
        modifier = modifier,
        shape = shape,
        gradientColors= gradientColors,
        viewModel = hiltViewModel<AvatarIconViewModel, AvatarIconViewModel.Factory>(
            key = key,
            creationCallback = { factory ->
                factory.create(player)
            },
        )
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun AvatarImage(
    modifier: Modifier = Modifier,
    shape: Shape = RectangleShape,
    gradientColors: List<Color> = AvatarImageDefaults.gradientColors,
    viewModel: AvatarIconViewModel
) {
    val imageRequest by viewModel.imageRequest.collectAsState()
    val progress by viewModel.imageProgress.collectAsState(null)
    val showProgress by remember {
        derivedStateOf {
            progress != null
        }
    }

    val animateProgress by animateFloatAsState(progress ?: 0f)

    var isError by remember { mutableStateOf(imageRequest == null) }

    val placeholder: Painter = rememberVectorPainter(Icons.TwoTone.AccountCircle)
    val painter: Painter = rememberAsyncImagePainter(
        imageRequest,
        onError = {
            isError = true
        },
        placeholder = placeholder
    )

    LaunchedEffect(imageRequest) {
        isError = imageRequest == null
    }

    Box (modifier){
        Image(
            painter = if (!isError && imageRequest != null) painter else placeholder,
            contentDescription = null,
            modifier = Modifier
                .fillMaxSize()
                .clip(shape)
                .graphicsLayer { alpha = imageAlpha }
                .drawWithContent {
                    drawContent()
                    drawRect(
                        brush = Brush.horizontalGradient(gradientColors),
                        blendMode = BlendMode.DstIn
                    )
                },
            contentScale = ContentScale.Fit
        )

        AnimatedVisibility(
            visible = showProgress,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
        ) {
            if (progress == null) return@AnimatedVisibility

            val strokeWidthPx = with(LocalDensity.current) {
                1.5.dp.toPx()
            }

            val trackStrokeWidthPx = with(LocalDensity.current) {
                1.dp.toPx()
            }

            if ((progress ?: -1f) <= 0f)
                CircularWavyProgressIndicator(
                    modifier = Modifier
                        .size(24.dp)
                        .padding(1.dp),
                    color = MaterialTheme.colorScheme.secondary,
                    stroke = Stroke(width = strokeWidthPx),
                    trackStroke = Stroke(width = trackStrokeWidthPx),
                    trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                )
            else
                CircularWavyProgressIndicator(
                    modifier = Modifier
                        .size(24.dp)
                        .padding(1.dp),
                    progress = { animateProgress },
                    color = MaterialTheme.colorScheme.secondary,
                    stroke = Stroke(width = strokeWidthPx),
                    trackStroke = Stroke(width = trackStrokeWidthPx),
                    trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                )
        }

    }
}


@HiltViewModel(assistedFactory = AvatarIconViewModel.Factory::class)
class AvatarIconViewModel @AssistedInject constructor(
    @param:ApplicationContext private val context: Context,
    avatarGenerationService: AvatarGenerationService,
    @Assisted private val player: Player
) : ViewModel() {
    val imageRequest = avatarGenerationService.generationFlow
        .filter {
            it is GenerationResult.Done && it.request.name == "${player.id}"
                    || it is GenerationResult.Working && it.request.name == "${player.id}"
        }
        .map {
            if (it is GenerationResult.Working) null
            else buildImageRequest(player)
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, buildImageRequest(player))

    val imageProgress: Flow<Float?> =
        avatarGenerationService.generationProgress
            .filter { (name, progress) ->
                name == "${player.id}"
            }.map { (name, progress) ->
                progress
            }
            .stateIn(viewModelScope, SharingStarted.Eagerly, null)


    private fun buildImageRequest(player: Player): ImageRequest? {
        val image = File(
            context.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
            "${player.id}.png"
        )
        return if (image.exists()) ImageRequest.Builder(context)
            .data(image)
            .crossfade(true)
            .build()
        else null
    }

    @AssistedFactory
    interface Factory {
        fun create(player: Player): AvatarIconViewModel
    }

}
