package com.zelgius.match_making.ui.match

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColor
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.DividerDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zelgius.match_making.Navigator
import com.zelgius.match_making.R
import com.zelgius.match_making.navigation.Route
import com.zelgius.match_making.data.repository.model.Player
import com.zelgius.match_making.data.repository.model.Team
import com.zelgius.match_making.ui.avatar.AvatarIcon
import com.zelgius.match_making.ui.DropDown
import com.zelgius.match_making.ui.GradientDivider
import com.zelgius.match_making.ui.applyIf
import com.zelgius.match_making.ui.avatar.AvatarImage
import com.zelgius.match_making.ui.avatar.AvatarImageDefaults
import com.zelgius.match_making.ui.border
import com.zelgius.match_making.ui.dashedBorder
import com.zelgius.match_making.ui.theme.Green800
import com.zelgius.match_making.ui.theme.MatchMakingTheme

@Composable
fun Match(navigator: Navigator, viewModel: MatchViewModel) {

    val uiState by viewModel.uiState.collectAsState()

    val editable by viewModel.editable.collectAsStateWithLifecycle(initialValue = true)

    MatchContent(
        uiState = uiState,
        onPlayerChanged = { player, position ->
            viewModel.setPlayerPosition(player, position)
        },
        onMatchValidated = {
            if (editable) {
                viewModel.saveCurrentMatch()
            } else {
                viewModel.finishMatches()
                navigator.navigate(Route.Home)
            }
        },
        onTeamWin = {
            viewModel.setWinner(it)
        },
        editable = editable
    )

    BackHandler(enabled = !editable) {
        // Nothing to do
    }
}


@OptIn(ExperimentalFoundationApi::class, ExperimentalAnimationApi::class)
@Composable
private fun MatchContent(
    uiState: UiState,
    editable: Boolean = true,
    onPlayerChanged: (Player?, position: Int) -> Unit = { _, _ -> },
    onTeamWin: (Team) -> Unit = {},
    onMatchValidated: () -> Unit = {},
) {
    Surface {
        Column(horizontalAlignment = Alignment.End) {
            Field(
                players = uiState.field1,
                allPlayers = uiState.allPlayers,
                editable = editable,
                modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
                onTeamWin = if (uiState.field1.all { it == null }) null else onTeamWin,
                onPlayerChanged = onPlayerChanged
            )

            Field(
                players = uiState.field2,
                allPlayers = uiState.allPlayers,
                editable = editable,
                modifier = Modifier.padding(top = 24.dp, start = 8.dp, end = 8.dp),
                onTeamWin = if (uiState.field2.all { it == null }) null else onTeamWin,
                onPlayerChanged = { player, position ->
                    onPlayerChanged(player, position + 4)
                }
            )

            Button(
                onClick = onMatchValidated, modifier = Modifier
                    .padding(end = 8.dp, top = 8.dp)
            ) {
                AnimatedContent(
                    targetState = editable,
                    transitionSpec = {
                        if (targetState) {
                            slideInHorizontally { width -> width } + fadeIn() togetherWith
                                    slideOutHorizontally { width -> -width } + fadeOut()
                        } else {
                            slideInHorizontally { width -> -width } + fadeIn() togetherWith
                                    slideOutHorizontally { width -> width } + fadeOut()
                        }.using(
                            SizeTransform(clip = false)
                        )
                    }
                ) { editable ->
                    Text(
                        text = if (editable) stringResource(id = R.string.go) else stringResource(
                            id = R.string.end_match
                        )
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .padding(8.dp)
                    .fillMaxHeight()
            ) {
                stickyHeader {
                    Column {
                        Text(stringResource(id = R.string.breaks))
                        GradientDivider()
                    }
                }
                items(uiState.breaks, key = { it.id }) {
                    Row(
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .animateItem(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AvatarIcon(player = it, modifier = Modifier.padding(end = 8.dp))
                        Text(it.name)
                    }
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
    onPlayerChanged: (Player?, position: Int) -> Unit = { _, _ -> },
    onTeamWin: ((Team) -> Unit)? = null
) {
    var field1Selected by remember {
        mutableStateOf<Boolean?>(null)
    }

    var field2Selected by remember {
        mutableStateOf<Boolean?>(null)
    }

    val onField1Clicked = {
        field1Selected = true
        field2Selected = false

        val (player1, player2) = players.subList(0, 2)
        if (player1 != null)
            onTeamWin?.invoke(Team(player1 = player1, player2 = player2))
    }

    Row(modifier) {
        FieldPart(
            isRightPart = false,
            players = players.subList(0, 2),
            allPlayers = listOf(null) + allPlayers,
            editable,
            field1Selected,
            onPlayerChanged = onPlayerChanged,
            onClicked = if (onTeamWin == null) null else onField1Clicked
        )

        val onField2Clicked = {
            field1Selected = false
            field2Selected = true

            val (player1, player2) = players.subList(2, players.size)
            if (player1 != null)
                onTeamWin?.invoke(Team(player1 = player1, player2 = player2))
        }

        FieldPart(
            isRightPart = true,
            players = players.subList(2, players.size),
            allPlayers = listOf(null) + allPlayers,
            editable,
            field2Selected,
            onPlayerChanged = { player, position -> onPlayerChanged.invoke(player, position + 2) },
            onClicked = if (onTeamWin == null) null else onField2Clicked
        )
    }
}

@Composable
private fun RowScope.FieldPart(
    isRightPart: Boolean,
    players: List<Player?>,
    allPlayers: List<Player?>,
    editable: Boolean = true,
    selected: Boolean? = null,
    onPlayerChanged: ((Player?, position: Int) -> Unit) = { _, _ -> },
    onClicked: (() -> Unit)? = null
) {
    val transition = updateTransition(selected, label = "selected state")
    val backgroundColor by transition.animateColor(label = "background color") { isSelected ->
        if (isSelected == true) Green800 else Color.Transparent
    }

    val alpha: Float by animateFloatAsState(targetValue = if (selected != false) 1f else 0.5f)

    var clickable by remember {
        mutableStateOf(onClicked != null)
    }
    clickable = onClicked != null && !editable

    Box(
        Modifier
            .background(backgroundColor)
            .alpha(alpha)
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
            .aspectRatio(5 / 4f, true)
            .applyIf(!editable) {
                clickable(enabled = clickable) {
                    onClicked?.invoke()
                }
            }, contentAlignment = Alignment.Center
    ) {

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            players.forEachIndexed { index, p ->
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(1f), contentAlignment = Alignment.Center
                ) {
                    PlayerCell(
                        player = p,
                        allPlayers = allPlayers.filter { it != p },
                        editable = editable,
                        firstPlayer = index == 0,
                        isRightPart = isRightPart,
                        onPlayerSelected = {
                            onPlayerChanged(it, index)
                        }
                    )
                }

                if (index != players.lastIndex) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(1.dp)
                            .background(
                                if(!isRightPart)
                                Brush.horizontalGradient(
                                    .5f to Color.Transparent,
                                    1f to MaterialTheme.colorScheme.onBackground,
                                )
                                else Brush.horizontalGradient(
                                    0f to MaterialTheme.colorScheme.onBackground,
                                    0.5f to Color.Transparent,
                                )
                            )
                    )
                }
            }
        }

        val springSpec = spring<Float>(
            stiffness = Spring.StiffnessMediumLow,
            dampingRatio = Spring.DampingRatioMediumBouncy
        )
        androidx.compose.animation.AnimatedVisibility(
            selected == true,
            modifier = Modifier.align(Alignment.Center),
            enter = scaleIn(springSpec) + fadeIn(springSpec),
            exit = scaleOut(springSpec) + fadeOut(springSpec),
        ) {
            Image(
                painter = painterResource(R.drawable.winner_price),
                contentDescription = null,
                modifier = Modifier.size(64.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PlayerCell(
    player: Player?,
    firstPlayer: Boolean = false,
    isRightPart: Boolean,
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

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (p != null) {
                        AvatarIcon(
                            player = p,
                            size = 32.dp,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    }
                    Text(text = p?.name ?: "---")
                }
            })
    } else {
        ConstraintLayout(Modifier.fillMaxSize()) {
            val (image, name) = createRefs()

            if (player != null) {
                AvatarImage(
                    gradientColors = if (isRightPart) AvatarImageDefaults.gradientColors.reversed() else AvatarImageDefaults.gradientColors,
                    player = player,
                    modifier = Modifier.constrainAs(image) {
                        top.linkTo(parent.top, if (firstPlayer) 2.dp else 0.dp)
                        bottom.linkTo(parent.bottom, if (!firstPlayer) 2.dp else 0.dp)

                        if (!isRightPart)
                            start.linkTo(parent.start, 2.dp)
                        else
                            end.linkTo(parent.end, 2.dp)

                        height = Dimension.fillToConstraints
                        width = Dimension.ratio("1:1")
                    },
                )
            }
            Text(
                text = player?.name ?: "---",
                textAlign = when {
                    player == null -> TextAlign.Center
                    isRightPart -> TextAlign.End
                    else -> TextAlign.Start
                },
                modifier = Modifier
                    .constrainAs(name) {
                        top.linkTo(parent.top, 8.dp)
                        bottom.linkTo(parent.bottom, 8.dp)

                        if (player != null) {
                            if (isRightPart) {
                                start.linkTo(parent.start)
                                end.linkTo(image.start, 8.dp)
                            } else {
                                start.linkTo(image.end, 8.dp)
                                end.linkTo(parent.end)
                            }
                        } else {
                            start.linkTo(parent.start)
                            end.linkTo(parent.end)
                        }

                        height = Dimension.wrapContent

                        width = Dimension.fillToConstraints
                    }
            )
        }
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
        Player(id = it.toLong(), name = "Player $it")
    }

    val uiState = UiState(
        field1 = players.subList(0, 2),
        field2 = players.subList(2, players.size),
        breaks = (7..11).map {
            Player(id = it.toLong(), name = "Breaks $it")
        },
        allPlayers = players
    )
    MatchMakingTheme {
        MatchContent(uiState)

    }
}