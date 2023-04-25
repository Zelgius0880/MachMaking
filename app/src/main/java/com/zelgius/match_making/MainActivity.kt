package com.zelgius.match_making

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.ModalBottomSheetLayout
import androidx.compose.material.ModalBottomSheetValue
import androidx.compose.material.Surface
import androidx.compose.material.rememberModalBottomSheetState
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.contentColorFor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.google.accompanist.navigation.animation.AnimatedNavHost
import com.google.accompanist.navigation.animation.composable
import com.google.accompanist.navigation.animation.rememberAnimatedNavController
import com.zelgius.match_making.ui.home.Home
import com.zelgius.match_making.navigation.AddPlayer
import com.zelgius.match_making.navigation.BottomSheetRoute
import com.zelgius.match_making.navigation.Route
import com.zelgius.match_making.ui.home.HomeViewModel
import com.zelgius.match_making.ui.match.Match
import com.zelgius.match_making.ui.match.MatchViewModel
import com.zelgius.match_making.ui.theme.MatchMakingTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.launch

@OptIn(
    ExperimentalAnimationApi::class, ExperimentalMaterialApi::class, ExperimentalComposeUiApi::class
)
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MatchMakingTheme {
                val bottomSheetState = rememberModalBottomSheetState(
                    initialValue = ModalBottomSheetValue.Hidden
                )

                var currentBottomSheet: BottomSheetRoute? by remember {
                    mutableStateOf(null)
                }

                val navController = rememberAnimatedNavController()
                val scope = rememberCoroutineScope()

                val navigator = remember {
                    Navigator(navController) {
                        currentBottomSheet = it

                        scope.launch {
                            if (it != null) {
                                bottomSheetState.show()
                            } else {
                                bottomSheetState.hide()
                            }
                        }
                    }
                }

                ModalBottomSheetLayout(
                    sheetState = bottomSheetState, sheetContent = {
                        currentBottomSheet?.screen?.let {
                            it()
                        } ?: kotlin.run {
                            Box(modifier = Modifier.fillMaxSize(0.51f))
                        }
                    },
                    sheetShape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                    sheetBackgroundColor = MaterialTheme.colorScheme.surface,
                    sheetContentColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier
                        .fillMaxSize()
                        .imePadding()
                ) {
                    AnimatedNavHost(
                        navController = navController,
                        startDestination = Route.Home.name
                    ) {
                        composable(Route.Home.name) {
                            val viewModel:HomeViewModel = hiltViewModel()
                            Home(navigator, viewModel)
                        }
                        composable(Route.Match.name) {
                            val viewModel: MatchViewModel = hiltViewModel()
                            Match(navigator, viewModel)
                        }
                    }
                }

                val keyboard = LocalSoftwareKeyboardController.current
                LaunchedEffect(bottomSheetState) {
                    snapshotFlow { bottomSheetState.isVisible }.collect { isVisible ->
                        if (!isVisible) {
                            keyboard?.hide()
                        }
                    }
                }
            }
        }
    }
}

class Navigator(
    private val navController: NavController,
    private val openBottomSheetListener: (BottomSheetRoute?) -> Unit
) {

    fun navigate(route: Route, clearStack: Boolean = false) {
        navController.navigate(route.name)  {
            if(clearStack) popUpTo(0)
        }
    }

    fun openBottomSheet(route: BottomSheetRoute) {
        this.openBottomSheetListener(route)
    }

    fun closeBottomSheet() {
        openBottomSheetListener(null)
    }
}