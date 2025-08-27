package com.zelgius.match_making.ui.player

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyItemScope
import androidx.compose.material3.CircularWavyProgressIndicator
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.paging.LoadState
import androidx.paging.compose.LazyPagingItems
import androidx.paging.compose.itemKey
import com.zelgius.match_making.R
import com.zelgius.match_making.data.repository.model.Player
import com.zelgius.match_making.ui.SwipeItem

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterial3ExpressiveApi::class)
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
            CircularWavyProgressIndicator()
        }

        LazyColumn(modifier.fillMaxSize()) {
            items(
                players.itemCount,
                key = players.itemKey { it.id }) { index ->
                val p = players[index]
                if (onDismiss != null) {
                    SwipeItem(onDismiss = {
                        if (it == SwipeToDismissBoxValue.EndToStart && p != null) {
                            onDismiss(p)
                        }

                    }, modifier = Modifier.animateItem()) {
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
    Column(Modifier.animateItem()) {
        p?.let {
            items(it)
        }

        HorizontalDivider(
            Modifier.padding(horizontal = 16.dp),
            DividerDefaults.Thickness,
            DividerDefaults.color
        )
    }
}