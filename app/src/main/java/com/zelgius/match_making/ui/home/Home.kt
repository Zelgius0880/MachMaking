@file:OptIn(ExperimentalMaterial3Api::class)

package com.zelgius.match_making.ui.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.Add
import androidx.compose.material.icons.twotone.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.LoadStates
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.collectAsLazyPagingItems
import com.zelgius.match_making.Navigator
import com.zelgius.match_making.R
import com.zelgius.match_making.navigation.AddPlayer
import com.zelgius.match_making.navigation.Route
import com.zelgius.match_making.navigation.SelectPlayer
import com.zelgius.match_making.data.repository.model.Player
import com.zelgius.match_making.data.repository.model.PlayerPreference
import com.zelgius.match_making.ui.player.PlayerItem
import com.zelgius.match_making.ui.player.PlayerList
import com.zelgius.match_making.ui.theme.MatchMakingTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch

@Composable
fun Home(navigator: Navigator, viewModel: HomeViewModel) {
    val hasPlayer: Boolean by viewModel.hasPlayers.collectAsStateWithLifecycle(initialValue =false)
    val (snackbarMessageState, setSnackBarState) = remember { mutableStateOf<Message?>(null) } // Just to keep in mind that it exists. Same as using delegates, but possibly more scalable
    var snackBarVisibility by remember {
        mutableStateOf(false)
    }

    val addPlayer = AddPlayer {
        viewModel.insertPlayer(it)
        navigator.closeBottomSheet()
    }

    val players: LazyPagingItems<Player> =
        viewModel.playersForCurrentVersion.collectAsLazyPagingItems()
    val remainingPlayers: LazyPagingItems<Player> =
        viewModel.remainingPlayers.collectAsLazyPagingItems()

    LaunchedEffect(Unit) {
        viewModel.init()
    }

    LaunchedEffect(null){
        if(viewModel.hasMatchInProgress()) navigator.navigate(Route.Match)
    }

    Surface {
        Box {
            HomeContent(players,
                onAddClicked = {
                    if (!hasPlayer) navigator.openBottomSheet(addPlayer)
                    else navigator.openBottomSheet(
                        SelectPlayer(remainingPlayers,
                            {
                                navigator.closeBottomSheet()
                                navigator.openBottomSheet(addPlayer)
                            },
                            {
                                viewModel.linkUserForCurrentSession(it)
                                navigator.closeBottomSheet()
                            }
                        )
                    )
                },
                setPlayerPreference = { player, preference ->
                    viewModel.setPreference(player, preference)
                },
                onPlayerRemoved = {
                    viewModel.removePlayer(it)
                },
                matchMaking = {
                    navigator.navigate(Route.Match)
                },
                settings = {
                    navigator.navigate(Route.Settings)
                }
            )

            AnimatedVisibility(
                visible = snackBarVisibility, Modifier
                    .padding(8.dp)
                    .align(Alignment.BottomCenter)
            ) {
                snackbarMessageState?.let {
                    val message = stringResource(id = it.message)

                    when (it) {
                        is Success -> Snackbar(
                        ) { Text(text = message) }

                        is Error -> Snackbar(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        ) {
                            Text(
                                text = message,
                                style = TextStyle.Default.copy(MaterialTheme.colorScheme.onErrorContainer)
                            )
                        }
                    }
                }
            }

            LaunchedEffect(key1 = null) {
                launch {
                    viewModel.message.collect {
                        setSnackBarState(it)

                        snackBarVisibility = true
                        delay(2000)
                        snackBarVisibility = false
                    }

                }
            }
        }
    }
}

@Composable
private fun HomeContent(
    players: LazyPagingItems<Player>,
    onAddClicked: () -> Unit = {},
    onPlayerRemoved: (Player) -> Unit = {},
    setPlayerPreference: (Player, PlayerPreference) -> Unit = { _, _ -> },
    matchMaking: () -> Unit = {},
    settings: () -> Unit = {}
) {
    Column(horizontalAlignment = Alignment.End) {

        IconButton(onClick = { settings() }) {
            Icon(
                Icons.TwoTone.Settings,
                contentDescription = stringResource(id = R.string.content_description_settings)
            )
        }

        Row {
            Spacer(modifier = Modifier.weight(1f))
            Button(onClick = { matchMaking() }, modifier = Modifier.padding(start = 8.dp), enabled = players.itemCount > 0) {
                Text("${stringResource(id = R.string.match_making)} \uD83C\uDFF8")
            }
            Spacer(modifier = Modifier.weight(1f))
        }

        Box(Modifier.fillMaxSize()) {

            PlayerList(players = players, onDismiss = onPlayerRemoved) {
                PlayerItem(it, onPreferenceChanged = { p ->
                    setPlayerPreference(it, p)
                })
            }

            FloatingActionButton(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp),
                onClick = onAddClicked
            ) {
                Icon(
                    Icons.TwoTone.Add,
                    contentDescription = stringResource(id = R.string.content_description_add)
                )
            }
        }
    }
}

@Preview
@Composable
fun HomeContentPreview() {
    MatchMakingTheme {
        HomeContent(flow {
            emit(
                PagingData.from(
                    (1..5).map {
                        Player(id = it.toLong(), name = "Player $it")
                    },
                    sourceLoadStates = LoadStates(
                        LoadState.NotLoading(false),
                        LoadState.NotLoading(false),
                        LoadState.NotLoading(false)
                    )
                )
            )
        }.collectAsLazyPagingItems())
    }
}

@Preview
@Composable
fun HomeContentPreviewEmpty() {
    MatchMakingTheme {
        HomeContent(flow {
            emit(
                PagingData.empty<Player>(
                    sourceLoadStates = LoadStates(
                        LoadState.NotLoading(
                            false
                        ), LoadState.NotLoading(false), LoadState.NotLoading(false)
                    )
                )
            )
        }.collectAsLazyPagingItems())
    }
}