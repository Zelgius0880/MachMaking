package com.zelgius.match_making

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.LaunchedEffect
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
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.zelgius.match_making.domain.generation.GenerateAvatarUseCase
import com.zelgius.match_making.navigation.BottomSheetRoute
import com.zelgius.match_making.navigation.Route
import com.zelgius.match_making.ui.home.Home
import com.zelgius.match_making.ui.home.HomeViewModel
import com.zelgius.match_making.ui.match.Match
import com.zelgius.match_making.ui.match.MatchViewModel
import com.zelgius.match_making.ui.settings.Settings
import com.zelgius.match_making.ui.settings.SettingsViewModel
import com.zelgius.match_making.ui.theme.MatchMakingTheme
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.lifecycle.HiltViewModel
import jakarta.inject.Inject
import kotlinx.coroutines.launch

@OptIn(
    ExperimentalAnimationApi::class, ExperimentalComposeUiApi::class
)
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    val viewModel: MainActivityViewModel by viewModels()

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel.init()
        setContent {
            var showBottomSheet by remember {
                mutableStateOf(false)
            }
            MatchMakingTheme {
                val bottomSheetState = rememberModalBottomSheetState(
                    skipPartiallyExpanded = true
                )

                var currentBottomSheet: BottomSheetRoute? by remember {
                    mutableStateOf(null)
                }

                val navController = rememberNavController()
                val scope = rememberCoroutineScope()

                val navigator = remember {
                    Navigator(navController) {
                        currentBottomSheet = it

                        scope.launch {
                            if (it != null) {
                                showBottomSheet = true
                                bottomSheetState.expand()
                            } else {
                                showBottomSheet = false
                                bottomSheetState.hide()
                            }
                        }
                    }
                }
                Scaffold { padding ->
                    NavHost(
                        modifier = Modifier.padding(padding),
                        navController = navController,
                        startDestination = Route.Home.name
                    ) {
                        composable(Route.Home.name) {
                            val viewModel: HomeViewModel = hiltViewModel()
                            Home(navigator, viewModel)
                        }
                        composable(Route.Match.name) {
                            val viewModel: MatchViewModel = hiltViewModel()
                            Match(navigator, viewModel)
                        }

                        composable(Route.Settings.name) {
                            val viewModel: SettingsViewModel = hiltViewModel()
                            Settings(viewModel)
                        }
                    }
                }


                if(showBottomSheet) {
                    ModalBottomSheet(
                        modifier = Modifier
                            .fillMaxSize()
                            .imePadding(),
                        onDismissRequest = {showBottomSheet = false},
                        sheetState = bottomSheetState,
                        content = {
                            currentBottomSheet?.screen?.let {
                                it()
                            } ?: kotlin.run {
                                Box(modifier = Modifier.fillMaxSize(0.51f))
                            }
                        },
                        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                        containerColor = MaterialTheme.colorScheme.surface,
                        contentColor = MaterialTheme.colorScheme.onSurface,

                        )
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


    @HiltViewModel
    class MainActivityViewModel @Inject constructor(
        private val generateAvatarUseCase: GenerateAvatarUseCase,
    ) : ViewModel() {
        fun init() {
            viewModelScope.launch {
                generateAvatarUseCase.execute()
            }
        }
    }
}

class Navigator(
    private val navController: NavController,
    private val openBottomSheetListener: (BottomSheetRoute?) -> Unit
) {

    fun navigate(route: Route, clearStack: Boolean = false) {
        navController.navigate(route.name) {
            if (clearStack) popUpTo(0)
        }
    }

    fun openBottomSheet(route: BottomSheetRoute) {
        this.openBottomSheetListener(route)
    }

    fun closeBottomSheet() {
        openBottomSheetListener(null)
    }
}