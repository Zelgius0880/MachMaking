package com.zelgius.match_making.ui.match

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import com.zelgius.match_making.Navigator
import com.zelgius.match_making.ui.theme.MatchMakingTheme

@Composable
fun Match(navigator: Navigator, viewModel: MatchViewModel = hiltViewModel()){
}


@Composable
private fun MatchContent() {

}

@Composable
@Preview
fun MatchContentPreview() {
    MatchMakingTheme {
        MatchContent()
    }
}