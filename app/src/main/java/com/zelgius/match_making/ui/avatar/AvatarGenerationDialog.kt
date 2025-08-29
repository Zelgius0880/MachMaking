package com.zelgius.match_making.ui.avatar

import android.content.Context
import android.os.Environment
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import com.zelgius.match_making.R
import com.zelgius.match_making.data.repository.model.Player
import com.zelgius.match_making.domain.generation.Avatar
import com.zelgius.match_making.domain.generation.AvatarGenerationService
import com.zelgius.match_making.domain.generation.GenerateAvatarUseCase
import com.zelgius.match_making.domain.generation.GenerationRequest
import com.zelgius.match_making.ui.BottomSheet
import com.zelgius.match_making.ui.theme.MatchMakingTheme
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AvatarGenerationDialog(
    viewModel: AvatarGenerationViewModel,
    onDismiss: (generating: Boolean) -> Unit
) {
    val selected by viewModel.selectedAvatar.collectAsState()

    AvatarGenerationDialog(
        selected = selected,
        onAvatarSelected = viewModel::onAvatarSelected,
        onDismiss = { onDismiss(false) },
        onGenerate = {
            viewModel.startGeneration()
            onDismiss(true)
        }
    )
}

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
private fun AvatarGenerationDialog(
    selected: Avatar? = null,
    onAvatarSelected: (Avatar) -> Unit = {},
    onDismiss: () -> Unit = {},
    onGenerate: () -> Unit = {},
    sheetState: SheetState = rememberModalBottomSheetState()
) {
    ModalBottomSheet(sheetState = sheetState, onDismissRequest = onDismiss) {
        Column {
            Text(
                stringResource(R.string.select_avatar),
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = 8.dp)
            )
            FlowRow(
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
            ) {
                Avatar.entries.forEach {
                    AvatarItem(
                        it,
                        modifier = Modifier.padding(4.dp),
                        isSelected = it == selected,
                    ) {
                        onAvatarSelected(it)
                    }
                }
            }
            Button(
                onClick = onGenerate,
                enabled = selected != null,
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(end = 8.dp)
            ) {
                Text(stringResource(R.string.generate))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview
@Composable
private fun AvatarGenerationDialogPreview() = MatchMakingTheme {
    var selected: Avatar? by remember { mutableStateOf(null) }
    AvatarGenerationDialog(selected = selected, onAvatarSelected = {
        selected = it
    })
}

@Composable
private fun AvatarItem(
    avatar: Avatar,
    modifier: Modifier = Modifier,
    isSelected: Boolean = false,
    onClick: () -> Unit
) {
    val animatedColor by animateColorAsState(
        if (isSelected) MaterialTheme.colorScheme.primary
        else MaterialTheme.colorScheme.surfaceContainerHigh
    )

    val interactionSource = remember { MutableInteractionSource() }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.clickable(
            indication = null,
            interactionSource = interactionSource,
            onClick = onClick,
        )
    ) {
        Image(
            painterResource(avatar.image()),
            contentDescription = stringResource(avatar.string()),
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = LocalIndication.current,
                    onClick = onClick
                )
                .background(animatedColor)
                .padding(8.dp)
        )
        Text(
            stringResource(avatar.string()),
            modifier = Modifier.padding(vertical = 0.dp),
            style = MaterialTheme.typography.bodyMedium


        )
    }
}


@Preview
@Composable
private fun AvatarItemPreview() = MaterialTheme {
    AvatarItem(Avatar.entries.random()) {}
}


fun Avatar.image(): Int = when (this) {
    Avatar.Bird -> R.drawable.avatar_bird
    Avatar.Capybara -> R.drawable.avatar_capybara
    Avatar.Cat -> R.drawable.avatar_cat
    Avatar.Dog -> R.drawable.avatar_dog
    Avatar.Fox -> R.drawable.avatar_fox
    Avatar.Mouse -> R.drawable.avatar_mouse
    Avatar.Otter -> R.drawable.avatar_otter
    Avatar.Panda -> R.drawable.avatar_panda
    Avatar.Racoon -> R.drawable.avatar_raccoon
    Avatar.RedPanda -> R.drawable.avatar_red_panda
}

@HiltViewModel(assistedFactory = AvatarGenerationViewModel.Factory::class)
class AvatarGenerationViewModel @AssistedInject constructor(
    @param:ApplicationContext private val context: Context,
    private val generateAvatarUseCase: GenerateAvatarUseCase,
    @Assisted private val player: Player
) : ViewModel() {
    private val _selectedAvatar = MutableStateFlow<Avatar?>(null)
    val selectedAvatar = _selectedAvatar.asStateFlow()

    fun startGeneration() {
        val avatar = selectedAvatar.value ?: return
        File(
            context.getExternalFilesDir(Environment.DIRECTORY_PICTURES),
            "${player.id}.png"
        ).delete()

        generateAvatarUseCase.execute(player = player, animal = avatar)
        _selectedAvatar.value = null
    }

    fun onAvatarSelected(avatar: Avatar) {
        _selectedAvatar.value = avatar
    }

    @AssistedFactory
    interface Factory {
        fun create(player: Player): AvatarGenerationViewModel
    }
}

fun Avatar.string(): Int = when (this) {
    Avatar.Bird -> R.string.image_generation_bird
    Avatar.Capybara -> R.string.image_generation_capybara
    Avatar.Cat -> R.string.image_generation_cat
    Avatar.Dog -> R.string.image_generation_dog
    Avatar.Fox -> R.string.image_generation_fox
    Avatar.Mouse -> R.string.image_generation_mouse
    Avatar.Otter -> R.string.image_generation_otter
    Avatar.Panda -> R.string.image_generation_panda
    Avatar.Racoon -> R.string.image_generation_racoon
    Avatar.RedPanda -> R.string.image_generation_firefox
}