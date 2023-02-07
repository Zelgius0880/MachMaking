package com.zelgius.match_making.ui.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.items
import com.zelgius.match_making.R
import com.zelgius.match_making.repository.model.Player

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PlayerList(
    players: LazyPagingItems<Player>,
    modifier: Modifier = Modifier,
    items: @Composable LazyItemScope.(Player) -> Unit
) {
    Box {
        AnimatedVisibility(visible = players.itemCount == 0, Modifier.align(Alignment.Center)) {
            Text(text = stringResource(id = R.string.no_player))
        }
        LazyColumn(modifier.fillMaxSize()) {
            items(players, key = { item -> item.id }) {
                Column(Modifier.animateItemPlacement()) {
                    it?.let {
                        items(it)
                    }

                    Divider(Modifier.padding(horizontal = 16.dp))
                }
            }
        }
    }
}