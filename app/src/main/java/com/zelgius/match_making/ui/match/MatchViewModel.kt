package com.zelgius.match_making.ui.match

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zelgius.match_making.domain.match.CreateMatchUseCase
import com.zelgius.match_making.domain.match.LoadCurrentMatchUseCase
import com.zelgius.match_making.domain.match.SaveCurrentMatchResult
import com.zelgius.match_making.domain.match.SaveCurrentMatchUseCase
import com.zelgius.match_making.domain.match.SwapPositionUseCase
import com.zelgius.match_making.getValue
import com.zelgius.match_making.setValue
import com.zelgius.match_making.data.repository.MatchRepository
import com.zelgius.match_making.data.repository.model.Match
import com.zelgius.match_making.data.repository.model.Player
import com.zelgius.match_making.data.repository.model.Session
import com.zelgius.match_making.data.repository.model.Team
import com.zelgius.match_making.data.repository.model.sameAs
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MatchViewModel @Inject constructor(
    private val matchRepository: MatchRepository,
    private val loadCurrentMatchUseCase: LoadCurrentMatchUseCase,
    private val createMatchUseCase: CreateMatchUseCase,
    private val saveCurrentMatchUseCase: SaveCurrentMatchUseCase
) : ViewModel() {
    companion object {
        const val MAX_AVAILABLE_PLAYERS = 8
        const val MIN_REQUIRED_PLAYERS = 2
    }

    private val _uiState = MutableStateFlow(UiState())
    private val swapPositionUseCase = SwapPositionUseCase()
    val uiState = _uiState.asStateFlow()


    val editable = uiState
        .map {
            it.currentMatches.isEmpty()
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    init {
        viewModelScope.launch {
            loadCurrentMatch()

            if (uiState.value.currentMatches.isEmpty()) createMatches()
        }
    }

    private suspend fun loadCurrentMatch() {
        var uiState by _uiState
        uiState = uiState.copy(isLoading = true)

        val result = loadCurrentMatchUseCase.execute()

        if (result != null) {
            uiState = uiState.copy(
                isLoading = false,
                field1 = result.field1,
                field2 = result.field2,
                breaks = result.breaks,
                currentSession = result.session,
                currentMatches = result.currentMatches,
                allPlayers = result.allPlayers
            )
        }

    }


    private fun createMatches() {
        load {
            var uiState by _uiState
            createMatchUseCase.execute(uiState.currentSession ?: return@load)
                .onSuccess {
                    uiState = uiState.copy(
                        isLoading = false,
                        field1 = it.field1,
                        field2 = it.field2,
                        breaks = it.breaks,
                    )
                }
                .onFailure {
                    uiState = uiState.copy(error = Error.InconsistentMatchMaking, isLoading = false)
                }
        }
    }

    fun setPlayerPosition(player: Player?, position: Int) {
        var uiState by _uiState
        val (field1, field2,_, allPlayers) = uiState

        val result = swapPositionUseCase.execute(field1, field2, allPlayers, player, position)
        uiState = uiState.copy(field1 = result.field1, field2 = result.field2, breaks = result.breaks)
    }


    fun saveCurrentMatch() {
        var uiState by _uiState

        val (field1, field2, breaks) = uiState

        load {
            val result = saveCurrentMatchUseCase.execute(
                uiState.currentSession ?: return@load,
                field1,
                field2,
                breaks
            )

            uiState = when (result) {
                is SaveCurrentMatchResult.Success -> {
                    uiState.copy(currentMatches = result.matches, isLoading = false)
                }

                SaveCurrentMatchResult.InconsistentMatchMaking -> {
                    uiState.copy(error = Error.InconsistentMatchMaking, isLoading = false)
                }
            }
        }
    }

    fun setWinner(winner: Team) {
        val uiState by _uiState
        val currentMatches = uiState.currentMatches

        currentMatches.find {
            it.team1.sameAs(winner) || it.team2.sameAs(winner)
        }?.let {
            viewModelScope.launch {
                matchRepository.update(it.team1.copy(victory = it.team1.sameAs(winner)))
                matchRepository.update(it.team2.copy(victory = it.team2.sameAs(winner)))
            }
        }
    }

    fun finishMatches() {
        val uiState by _uiState
        val currentMatches = uiState.currentMatches
        val currentSession = uiState.currentSession ?: return

        viewModelScope.launch {
            currentMatches.forEach {
                matchRepository.update(it.copy(finished = true), currentSession)
            }
        }
    }

    private fun load(block: suspend () -> Unit) {
        var uiState by _uiState
        uiState = uiState.copy(isLoading = true, error = null)
        viewModelScope.launch {
            block()
        }
    }

}

data class UiState(
    val field1: List<Player?> = List(4) { null },
    val field2: List<Player?> = List(4) { null },
    val breaks: List<Player> = emptyList(),
    val allPlayers: List<Player> = emptyList(),
    val isLoading: Boolean = true,
    val currentSession: Session? = null,
    val currentMatches: List<Match> = emptyList(),
    val error: Error? = null
)

enum class Error {
    InconsistentMatchMaking
}
