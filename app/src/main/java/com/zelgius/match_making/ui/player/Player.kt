package com.zelgius.match_making.ui.player

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.with
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.DismissDirection
import androidx.compose.material.DismissValue
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.FractionalThreshold
import androidx.compose.material.SwipeToDismiss
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.twotone.KeyboardArrowDown
import androidx.compose.material.rememberDismissState
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.zelgius.match_making.R
import com.zelgius.match_making.repository.model.Player
import com.zelgius.match_making.repository.model.PlayerPreference
import com.zelgius.match_making.ui.DropDown
import com.zelgius.match_making.ui.SwipeItem
import com.zelgius.match_making.ui.theme.MatchMakingTheme

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
@Composable
fun PlayerItem(
    player: Player,
    onDelete: (Player) -> Unit = {},
    onPreferenceChanged: (PlayerPreference) -> Unit
) {
    val dismissState = rememberDismissState(confirmStateChange = {
        if (it == DismissValue.DismissedToStart) onDelete(player)
        true
    })

    println(player)

    SwipeItem(dismissState) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = player.name)
            Spacer(modifier = Modifier.weight(1f))
            PlayerChoice(default = player.preference, onPreferenceChanged)
        }
    }
}

@OptIn(ExperimentalAnimationApi::class)
@ExperimentalMaterial3Api
@Composable
fun PlayerChoice(default: PlayerPreference, onPreferenceChanged: (PlayerPreference) -> Unit) {
    DropDown(default = default, items = listOf(
        PlayerPreference.None,
        PlayerPreference.Single,
        PlayerPreference.Double,
        PlayerPreference.Break
    ),
        onItemSelected = {onPreferenceChanged(it)},
        content = {
            PlayerPreference(it)
        }
    )
}

@Composable
private fun PlayerPreference(preference: PlayerPreference, modifier: Modifier = Modifier) {
    Text(
        text = stringResource(
            id = when (preference) {
                PlayerPreference.Single -> R.string.player_preference_single
                PlayerPreference.Double -> R.string.player_preference_double
                PlayerPreference.Break -> R.string.player_preference_break
                PlayerPreference.None -> R.string.player_preference_none
            }
        ), modifier.padding(start = 8.dp)
    )
}

@Composable
@Preview
fun PlayerPreview() {
    MatchMakingTheme {
        PlayerItem(player = Player(name = "Player 1")) {}
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
@Preview
fun PlayerChoicePreview() {
    MatchMakingTheme {
        PlayerChoice(PlayerPreference.None) {}
    }
}
