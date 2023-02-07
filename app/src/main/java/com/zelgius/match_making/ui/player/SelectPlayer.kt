package com.zelgius.match_making.ui.player

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.paging.PagingData
import androidx.paging.compose.LazyPagingItems
import com.zelgius.match_making.R
import com.zelgius.match_making.repository.model.Player
import com.zelgius.match_making.ui.BottomSheet
import kotlinx.coroutines.flow.Flow

@Composable
fun SelectPlayer(
    players: LazyPagingItems<Player>,
    onNewPlayer: () -> Unit = {},
    onPlayerSelected: (Player) -> Unit = {}
) {
    BottomSheet(
        header = { Text(text = stringResource(id = R.string.select_player)) },
        footer = {
            Button(onClick = onNewPlayer, Modifier.align(Alignment.CenterEnd)) {
                Text(text = stringResource(id = R.string.new_player))
            }
        }
    ) {
        PlayerList(players = players, modifier = Modifier.heightIn(0.dp, 150.dp)) {
            Text(text = it.name, modifier = Modifier
                .fillMaxWidth()
                .clickable { onPlayerSelected(it) }
                .padding(8.dp)

            )
        }
    }
}