package com.zelgius.match_making.domain.match

import com.zelgius.match_making.data.repository.MatchRepository
import com.zelgius.match_making.data.repository.PlayerRepository
import com.zelgius.match_making.data.repository.SessionRepository
import com.zelgius.match_making.data.repository.model.Match
import com.zelgius.match_making.data.repository.model.Player
import com.zelgius.match_making.data.repository.model.Session
import com.zelgius.match_making.data.repository.model.plus
import jakarta.inject.Inject
import java.time.LocalDate

class LoadCurrentMatchUseCase@Inject constructor(
    private val matchRepository: MatchRepository,
    private val sessionRepository: SessionRepository,
    private val playerRepository: PlayerRepository
) {
    suspend fun execute(date: LocalDate = LocalDate.now()): LoadMatchResult? {
        val session =
            sessionRepository.currentSession(date) ?: return null
        var field1: List<Player?> = List(4) { null }
        var field2: List<Player?> = List(4) { null }
        val currentMatches = matchRepository.getCurrentMatchForSession(session)
        if (currentMatches.isNotEmpty()) {
            field1 = currentMatches.first().team1 + currentMatches.first().team2

            currentMatches.getOrNull(1)?.let {
                field2 = it.team1 + it.team2
            }
        }

        val breaks = buildList {
            currentMatches.forEach { addAll(matchRepository.getBreaks(it.id)) }
        }

        val allPlayers = playerRepository.getBySession(session)

        return LoadMatchResult(session, field1, field2, breaks, currentMatches, allPlayers)
    }
}

data class LoadMatchResult(
    val session: Session,
    val field1: List<Player?>,
    val field2: List<Player?>,
    val breaks: List<Player>,
    val currentMatches: List<Match>,
    val allPlayers: List<Player>
)
