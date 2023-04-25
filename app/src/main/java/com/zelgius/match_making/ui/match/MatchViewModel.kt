package com.zelgius.match_making.ui.match

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zelgius.match_making.repository.MatchRepository
import com.zelgius.match_making.repository.PlayerRepository
import com.zelgius.match_making.repository.SessionRepository
import com.zelgius.match_making.repository.model.Match
import com.zelgius.match_making.repository.model.Player
import com.zelgius.match_making.repository.model.PlayerPreference
import com.zelgius.match_making.repository.model.PlayerWithCount
import com.zelgius.match_making.repository.model.Session
import com.zelgius.match_making.repository.model.Team
import com.zelgius.match_making.repository.model.plus
import com.zelgius.match_making.repository.model.sameAs
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapMerge
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class MatchViewModel @Inject constructor(
    private val playerRepository: PlayerRepository,
    sessionRepository: SessionRepository,
    private val matchRepository: MatchRepository
) : ViewModel() {
    companion object {
        const val MAX_AVAILABLE_PLAYERS = 8
        const val MIN_REQUIRED_PLAYERS = 2
    }

    private val _field1 = MutableStateFlow<List<Player?>>(List(4) { null })
    val field1 = _field1.asStateFlow()

    private val _field2 = MutableStateFlow<List<Player?>>(List(4) { null })
    val field2 = _field2.asStateFlow()

    private val _breaks = MutableStateFlow<List<Player>>(emptyList())
    val breaks = _breaks.asStateFlow()

    private val _errors = MutableStateFlow<Error?>(null)
    val error = _errors.asStateFlow()

    private val currentSession: Flow<Session> = sessionRepository.getSessionFlow(LocalDate.now())
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)
        .filterNotNull()

    val allPlayers = currentSession.flatMapMerge {
        playerRepository.flowForSession(it)
    }

    private val currentMatches = MutableStateFlow<List<Match>>(emptyList())
    val editable = currentMatches
        .map {
            it.isEmpty()
        }
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    init {
        viewModelScope.launch {
            loadCurrentMatch()

            if (currentMatches.value.isEmpty()) createMatches()
        }
    }

    private suspend fun loadCurrentMatch() {
        currentMatches.value = matchRepository.getCurrentMatchForSession(currentSession.first())
            .takeIf { it.isNotEmpty() }?.apply {
                _field1.value = first().team1 + first().team2

                getOrNull(1)?.let {
                    _field1.value = it.team1 + it.team2
                }
            } ?: emptyList()

        currentMatches.value.let {
            _breaks.value = buildList {
                it.forEach { addAll(matchRepository.getBreaks(it.id)) }
            }
        }
    }


    private suspend fun createMatches() {
        val playersForSession = playerRepository.getForDate(LocalDate.now())
        val match = mutableMapOf<PlayerPreference, List<Player>>()

        val (noBreak, breaks) = createBreaks(playersForSession)
        match[PlayerPreference.Break] = breaks

        val (single, double) = createDouble(noBreak)

        match[PlayerPreference.Double] = sortPlayersForDouble(double)
        match[PlayerPreference.Single] = single

        _field1.value =
            (match[PlayerPreference.Single]?.takeIf { it.size >= 2 }?.subList(0, 2)?.let {
                List(4) { index -> if (index.isOdd) null else it[index / 2] }
            }
                ?: match[PlayerPreference.Double]?.takeIf { it.size >= 4 }?.subList(0, 4)).let {
                List(4) { index ->
                    it?.getOrNull(index)
                }
            }

        _field2.value = (if ((match[PlayerPreference.Single]?.size ?: 0) > 2) // 2 single generated
            match[PlayerPreference.Single]?.subList(2, 4)?.let {
                List(4) { index -> if (index.isOdd) null else it[index / 2] }
            }
        else if ((match[PlayerPreference.Single]?.size ?: 0) > 0) // A single generated
            match[PlayerPreference.Double]?.takeIf { it.size >= 4 }?.subList(0, 4)
        else
            match[PlayerPreference.Double]?.takeIf { it.size >= MAX_AVAILABLE_PLAYERS }
                ?.subList(4, MAX_AVAILABLE_PLAYERS))
            .let {
                List(4) { index ->
                    it?.getOrNull(index)
                }
            }

        _breaks.value = breaks
    }

    private suspend fun createBreaks(players: List<Player>): Result {
        val breakCounts = matchRepository.getBreakCounts(currentSession.first())
        val remainingPlayers = players
            .map { p ->
                breakCounts.find { it.player.id == p.id } ?: PlayerWithCount(p, 0)
            }
            .sortedBy { it.count }
            .toMutableList()
        val breaks = mutableListOf<Player>()

        val breakPlayers =
            remainingPlayers.filter { it.player.preference == PlayerPreference.Break }
                .toMutableList()

        while (remainingPlayers.size > MIN_REQUIRED_PLAYERS && breakPlayers.isNotEmpty()) {
            with(breakPlayers.removeFirst()) {
                breaks.add(player)
                remainingPlayers.remove(this)
            }

        }

        while (remainingPlayers.size > MAX_AVAILABLE_PLAYERS || remainingPlayers.size.isOdd) {
            val player = when (val count = breakPlayers.size) {
                1 -> breakPlayers.first()

                // Get the min break in players wanted a break
                in (2 until count) -> {
                    val min = breakCounts
                        .filter { it.player.preference == PlayerPreference.Break }
                        .minOfOrNull { it.count }

                    breakCounts.randomOf { it.count == min }
                }

                // No one wants a break
                else -> {
                    val min = remainingPlayers.minOfOrNull { it.count }
                    remainingPlayers.randomOf { it.count == min }
                }
            }

            if (player != null) {
                breaks.add(player.player)
                remainingPlayers.remove(player)
            } else break
        }

        return Result(remainingPlayers.map { it.player }, breaks)
    }

    private suspend fun createDouble(players: List<Player>): Result {
        var remaining = players.toMutableList()

        if (remaining.size == MAX_AVAILABLE_PLAYERS) return Result(
            emptyList(),
            remaining
        ) // nothing to manage. Not enough room for single. Only double

        val doublePlayers = remaining.filter { it.preference != PlayerPreference.Single }
            .toMutableList()

        if (remaining.size > 4 || doublePlayers.size > 2) {
            remaining = (remaining - doublePlayers.toSet()).toMutableList()

            if (doublePlayers.size % 4 != 0 || doublePlayers.isEmpty()) {
                val singlePlayerCount =
                    matchRepository.getSingleCounts(currentSession.first(), remaining)

                val wantedSingle = singlePlayerCount
                    .filter { it.player.preference != PlayerPreference.Double }
                    .toMutableList()

                while (doublePlayers.size % 4 != 0 || wantedSingle.size > 4) {
                    val max = wantedSingle.maxOfOrNull { it.count }
                    wantedSingle.randomOf { it.count == max }?.apply {
                        remaining.remove(player)
                        wantedSingle.remove(this)
                        doublePlayers.add(player)
                    }
                }
            }
            return Result(remaining, doublePlayers)
        } else return Result(remaining, emptyList())

    }

    fun setPlayerPosition(player: Player?, position: Int) {
        _errors.value = null
        fun replace(
            flow: MutableStateFlow<List<Player?>>,
            position: Int,
            otherFlow: MutableStateFlow<List<Player?>>
        ) {
            val list = flow.value.toMutableList()
            val oldPlayer = list[position]
            list[position] = player

            val indexOfF1 = flow.value.indexOf(player)
            if (indexOfF1 >= 0 && indexOfF1 != position) list[indexOfF1] = null

            flow.value = list

            if (oldPlayer != null) {
                _breaks.value = (_breaks.value + oldPlayer).sortedBy { it.name }
            } else if (player != null) {
                _breaks.value = _breaks.value - player
            }

            val indexOfF2 = otherFlow.value.indexOf(player)
            if (indexOfF2 >= 0) {
                otherFlow.value = otherFlow.value.toMutableList().apply {
                    this[indexOfF2] = null
                }
            }
        }
        when (position) {
            in 0..3 -> replace(_field1, position, _field2)
            else -> replace(_field2, position - 4, _field1)
        }
    }

    private suspend fun sortPlayersForDouble(players: List<Player>): List<Player> {
        val list = players.toMutableList()
        return buildList {
            while (list.isNotEmpty()) {
                val player = list.removeFirst()
                add(player)

                val teammate = matchRepository.getTeamCount(currentSession.first(), player, list)
                    .shuffled()
                    .minBy { it.count }
                    .player

                list.remove(teammate)
                add(teammate)
            }
        }
    }

    fun saveCurrentMatch() {
        val matches = mutableListOf<Match>()

        var breaks = breaks.value
        viewModelScope.launch {
            listOf(field1.value, field2.value).forEach { field ->
                if (field.any { it != null }) {
                    val (player1, player2, player3, player4) = field

                    val p1 = player1 ?: player2
                    val p3 = player3 ?: player4

                    if (p1 == null || p3 == null) {
                        _errors.value = Error.InconsistentMatchMaking
                        return@launch
                    }

                    val match = Match(
                        team1 = Team(
                            player1 = p1,
                            player2 = if (player1 == null) null else player2
                        ),
                        team2 = Team(
                            player1 = p3,
                            player2 = if (player3 == null) null else player4
                        ),
                    )
                    matches.add(matchRepository.saveMatch(currentSession.first(), match, breaks))
                    breaks =
                        emptyList() // Only insert breaks for the first match in order to avoid duplicates
                }
            }
            currentMatches.value = matches
        }
    }

    fun setWinner(winner: Team) {
        currentMatches.value.find {
            it.team1.sameAs(winner) || it.team2.sameAs(winner)
        }?.let {
            viewModelScope.launch {
                matchRepository.update(it.team1.copy(victory = it.team1.sameAs(winner)))
                matchRepository.update(it.team2.copy(victory = it.team2.sameAs(winner)))
            }
        }
    }

    fun finishMatches() {
        viewModelScope.launch {
            currentMatches.value.forEach {
                matchRepository.update(it.copy(finished = true), currentSession.first())
            }
        }
    }

    private data class Result(val remaining: List<Player>, val retained: List<Player>)

    enum class Error {
        InconsistentMatchMaking
    }

    private val Int.isOdd: Boolean
        get() = this % 2 == 1

    private fun <T> List<T>.randomOf(predicate: (T) -> Boolean): T? {
        return filter(predicate).takeIf { it.isNotEmpty() }
            ?.shuffled()
            ?.first()
    }
}