package com.zelgius.match_making.navigation

import androidx.compose.runtime.Composable
import androidx.paging.compose.LazyPagingItems
import com.zelgius.match_making.data.repository.model.Player
import com.zelgius.match_making.ui.player.AddPlayer
import com.zelgius.match_making.ui.player.SelectPlayer

sealed class BottomSheetRoute(val screen: @Composable () -> Unit)
class AddPlayer(onAdded: (String) -> Unit) : BottomSheetRoute({ AddPlayer(onAdded) })

class SelectPlayer(players: LazyPagingItems<Player>, onAdd: () -> Unit, onSelected: (Player) -> Unit) : BottomSheetRoute({ SelectPlayer(players, onAdd, onSelected) })