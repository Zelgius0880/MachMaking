package com.zelgius.match_making.ui.match

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.zelgius.match_making.Navigator
import com.zelgius.match_making.repository.model.Player
import com.zelgius.match_making.ui.DropDown
import com.zelgius.match_making.ui.border
import com.zelgius.match_making.ui.dashedBorder
import com.zelgius.match_making.ui.theme.MatchMakingTheme

@Composable
fun Match(navigator: Navigator, viewModel: MatchViewModel = hiltViewModel()) {
    val allPlayers by viewModel.allPlayers.collectAsState(initial = emptyList())
    val field1 by viewModel.field1.collectAsState(initial = List(4) { null })
    val field2 by viewModel.field2.collectAsState(initial = List(4) { null })
    val breaks by viewModel.breaks.collectAsState(initial = emptyList())

    MatchContent(field1 = field1, field2 = field2, breaks, allPlayers = allPlayers)
}


@Composable
private fun MatchContent(field1: List<Player?>, field2: List<Player?>, breaks: List<Player>, allPlayers: List<Player>) {
    Surface(modifier = Modifier.fillMaxSize()) {
        Column {
            Field(players = field1, allPlayers = allPlayers, modifier = Modifier.padding(8.dp))
            Field(players = field2, allPlayers = allPlayers, modifier = Modifier.padding(8.dp))

            LazyColumn {
                items(breaks) {
                    Text(it.name)
                }
            }
        }
    }
}

@Composable
private fun Field(
    players: List<Player?>,
    allPlayers: List<Player>,
    modifier: Modifier = Modifier,
    editable: Boolean = true,
    onPlayerChanged: (Player?, position: Int) -> Unit = { _, _ -> }
) {
    Row(modifier) {
        FieldPart(
            isRightPart = false,
            players = players.subList(0, 2),
            allPlayers = listOf(null) + allPlayers,
            editable,
            onPlayerChanged
        )
        FieldPart(
            isRightPart = true,
            players = players.subList(2, players.size),
            allPlayers = listOf(null) + allPlayers,
            editable,
            onPlayerChanged = { player, position -> onPlayerChanged(player, position + 2) }
        )
    }
}

@Composable
private fun RowScope.FieldPart(
    isRightPart: Boolean,
    players: List<Player?>,
    allPlayers: List<Player?>,
    editable: Boolean = true,
    onPlayerChanged: (Player?, position: Int) -> Unit = { _, _ -> }
) {
    Box(
        Modifier
            .border(
                left = if (isRightPart) 0.dp else 2.dp,
                right = if (isRightPart) 2.dp else 0.dp,
                top = 2.dp,
                bottom = 2.dp,
                color = MaterialTheme.colorScheme.onSurface
            )
            .dashedBorder(
                left = if (!isRightPart) 0.dp else 2.dp,
                right = if (!isRightPart) 2.dp else 0.dp,
                color = MaterialTheme.colorScheme.onSurface
            )
            .weight(1f)
            .aspectRatio(5 / 4f, true), contentAlignment = Alignment.Center
    ) {

        Column {
            players.forEachIndexed { index, p ->
                Box(modifier = Modifier
                    .fillMaxHeight()
                    .weight(1f), contentAlignment = Alignment.Center) {
                    PlayerCell(
                        player = p,
                        allPlayers = allPlayers,
                        editable = editable,
                        onPlayerSelected = {
                            onPlayerChanged(it, index)
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlayerCell(
    player: Player?,
    allPlayers: List<Player?>,
    editable: Boolean,
    onPlayerSelected: (Player?) -> Unit
) {
    if (editable) {
        DropDown(
            default = player,
            items = allPlayers,
            onItemSelected = onPlayerSelected,
            content = { p ->
                Text(text = p?.name ?: "---")
            })
    } else {
        Text(text = player?.name ?: "---")
    }
}

@Composable
@Preview
fun FieldPreview() {
    val players = (1..4).map {
        Player(name = "Player $it")
    }
    Column {
        Field(
            players.subList(0, 2) + listOf(null, null), allPlayers = players,
            Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
        )
        Field(players, allPlayers = players, editable = false)
    }
}

@Composable
@Preview
fun MatchContentPreview() {
    val players = (1..6).map {
        Player(name = "Player $it")
    }
    MatchMakingTheme {
        MatchContent(players.subList(0,2), players.subList(2,players.size), (1..6).map {
            Player(name = "Breaks $it")
        }, players)

    }
}