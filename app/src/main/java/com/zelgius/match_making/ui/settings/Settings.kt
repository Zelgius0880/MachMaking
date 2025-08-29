package com.zelgius.match_making.ui.settings

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.zelgius.match_making.data.repository.model.Player
import com.zelgius.match_making.data.repository.model.PlayerPreference
import com.zelgius.match_making.ui.avatar.AvatarGenerationDialog
import com.zelgius.match_making.ui.avatar.AvatarGenerationViewModel
import com.zelgius.match_making.ui.avatar.AvatarIconViewModel
import com.zelgius.match_making.ui.player.PlayerItem
import com.zelgius.match_making.ui.player.PlayerList

@Composable
fun Settings(viewModel: SettingsViewModel = hiltViewModel()) {
    val players: LazyPagingItems<Player> =
        viewModel.players.collectAsLazyPagingItems()
    var selectedPlayer: Player? by remember { mutableStateOf(null) }

    SettingsContent(
        players = players,
        onPlayerDeleted = {
            viewModel.deletePlayer(it)
        },
        onPreferenceSet = { player, preference ->
            viewModel.updatePreference(player, preference)
        },
        onPlayerClicked = {
            selectedPlayer = it
        }
    )

    val player = selectedPlayer
    if (player != null) {
        AvatarGenerationDialog(
            viewModel = hiltViewModel<AvatarGenerationViewModel, AvatarGenerationViewModel.Factory>(
                key = player.id.toString(),
                creationCallback = { factory ->
                    factory.create(player)
                },
            ),
            onDismiss = {
                selectedPlayer = null
            }
        )
    }
}

@Composable
private fun SettingsContent(
    players: LazyPagingItems<Player>,
    onPlayerDeleted: (Player) -> Unit = {},
    onPreferenceSet: (Player, PlayerPreference) -> Unit = { _, _ -> },
    onPlayerClicked: (Player) -> Unit = {}
) {
    PlayerList(players = players, onDismiss = onPlayerDeleted) {
        PlayerItem(it, onPreferenceChanged = { p ->
            onPreferenceSet(it, p)
        }, onClick = onPlayerClicked)
    }
}