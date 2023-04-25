package com.zelgius.match_making.ui.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.material.DismissState
import androidx.compose.material.DismissValue
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.rememberDismissState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.items
import com.zelgius.match_making.R
import com.zelgius.match_making.repository.model.Player
import com.zelgius.match_making.ui.SwipeItem

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterialApi::class)
@Composable
fun PlayerList(
    players: LazyPagingItems<Player>,
    modifier: Modifier = Modifier,
    onDismiss: ((Player) -> Unit)? = null,
    items: @Composable LazyItemScope.(Player) -> Unit
) {
    val isLoading = players.loadState.refresh is LoadState.Loading

    Box {
        AnimatedVisibility(
            visible = players.itemCount == 0 && !isLoading,
            Modifier.align(Alignment.Center)
        ) {
            Text(text = stringResource(id = R.string.no_player))
        }

        AnimatedVisibility(visible = isLoading, Modifier.align(Alignment.Center)) {
            CircularProgressIndicator()
        }

        LazyColumn(modifier.fillMaxSize()) {
            items(players, key = { item -> item.id }) { p ->
                if (onDismiss != null) {
                    val dismissState = rememberDismissState(confirmStateChange = {
                        if (it == DismissValue.DismissedToStart) p?.let {
                            onDismiss.invoke(p)
                        }
                        true
                    })

                    SwipeItem(dismissState) {
                        Cell(p, items)
                    }
                } else Cell(p, items)
            }
        }
    }
}

@Composable
@OptIn(ExperimentalFoundationApi::class)
private fun LazyItemScope.Cell(
    p: Player?,
    items: @Composable() (LazyItemScope.(Player) -> Unit)
) {
    Column(Modifier.animateItemPlacement()) {
        p?.let {
            items(it)
        }

        Divider(Modifier.padding(horizontal = 16.dp))
    }
}