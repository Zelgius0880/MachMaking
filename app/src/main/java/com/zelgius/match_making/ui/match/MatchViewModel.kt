package com.zelgius.match_making.ui.match

import androidx.compose.runtime.MutableState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.zelgius.match_making.repository.MatchRepository
import com.zelgius.match_making.repository.PlayerRepository
import com.zelgius.match_making.repository.SessionRepository
import com.zelgius.match_making.repository.model.Player
import com.zelgius.match_making.repository.model.PlayerPreference
import com.zelgius.match_making.repository.model.PlayerWithCount
import com.zelgius.match_making.repository.model.Session
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapMerge
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class MatchViewModel @Inject constructor(
    private val playerRepository: PlayerRepository,
    private val sessionRepository: SessionRepository,
    private val matchRepository: MatchRepository
) : ViewModel() {
    companion object {
        const val MAX_AVAILABLE_PLAYERS = 8
        const val MIN_REQUIRED_PLAYERS = 2
    }


    init {
        viewModelScope.launch {
            createMatches()
        }
    }

    private val matchMaking: MutableStateFlow<Map<PlayerPreference, List<Player>>> =
        MutableStateFlow(mapOf())

    val field1 = matchMaking.map { match ->
        (match[PlayerPreference.Single]?.takeIf { it.size >= 2 }?.subList(0, 2)?.let {
            List(4) { index -> if (index.isOdd) null else it[index / 2] }
        }
            ?: match[PlayerPreference.Double]?.takeIf { it.size >= 4 }?.subList(0, 4)).let {
            List(4) { index ->
                it?.getOrNull(index)
            }
        }
    }

    val field2 = matchMaking.map { match ->
        (if ((match[PlayerPreference.Single]?.size ?: 0) > 2) // 2 single generated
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
    }

    val breaks = matchMaking.map {
        it[PlayerPreference.Break] ?: emptyList()
    }

    private val currentSession: Flow<Session> = sessionRepository.getSessionFlow(LocalDate.now())
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)
        .filterNotNull()

    val allPlayers = currentSession.flatMapMerge {
        playerRepository.flowForSession(it)
    }

    private suspend fun createMatches() {
        val playersForSession = playerRepository.getForDate(LocalDate.now())
        val matchMakingMap = mutableMapOf<PlayerPreference, List<Player>>()

        val (noBreak, breaks) = createBreaks(playersForSession)
        matchMakingMap[PlayerPreference.Break] = breaks

        val (single, double) = createDouble(noBreak)

        matchMakingMap[PlayerPreference.Double] = double
        matchMakingMap[PlayerPreference.Single] = single

        matchMaking.value = matchMakingMap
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

        if(remaining.size == MAX_AVAILABLE_PLAYERS) return Result(emptyList(), remaining) // nothing to manage. Not enough room for single. Only double

        val doublePlayers = remaining.filter { it.preference != PlayerPreference.Single }
            .toMutableList()

        if (remaining.size >= 4 || doublePlayers.size > 2) {
            remaining = (remaining - doublePlayers.toSet()).toMutableList()

            if(doublePlayers.size % 4 != 0 || doublePlayers.isEmpty()) {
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

    private fun sortPlayersForDouble(players: List<Player>) {

    }

    private data class Result(val remaining: List<Player>, val retained: List<Player>)

    private val Int.isOdd: Boolean
        get() = this % 2 == 1

    private fun <T> List<T>.randomOf(predicate: (T) -> Boolean): T? {
        return filter(predicate).takeIf { it.isNotEmpty() }
            ?.shuffled()
            ?.first()
    }

}