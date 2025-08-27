package com.zelgius.match_making.domain.match

import com.zelgius.match_making.data.repository.MatchRepository
import com.zelgius.match_making.data.repository.model.Match
import com.zelgius.match_making.data.repository.model.Player
import com.zelgius.match_making.data.repository.model.Session
import com.zelgius.match_making.data.repository.model.Team
import jakarta.inject.Inject

class SaveCurrentMatchUseCase@Inject constructor(
    private val matchRepository: MatchRepository,
) {
    suspend fun execute(session: Session, field1: List<Player?>, field2: List<Player?>, breaks:List<Player>): SaveCurrentMatchResult {
        val matches = mutableListOf<Match>()
        var breaks = breaks
        listOf(field1, field2).forEach { field ->
            if (field.any { it != null }) {
                val (player1, player2, player3, player4) = field

                val p1 = player1 ?: player2
                val p3 = player3 ?: player4

                if (p1 == null || p3 == null) {
                    return SaveCurrentMatchResult.InconsistentMatchMaking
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
                matches.add(matchRepository.saveMatch(session, match, breaks))
                breaks =
                    emptyList() // Only insert breaks for the first match in order to avoid duplicates
            }
        }

        return SaveCurrentMatchResult.Success(matches)
    }
}

sealed interface SaveCurrentMatchResult {
    data class Success(val matches: List<Match>) : SaveCurrentMatchResult
    object InconsistentMatchMaking : SaveCurrentMatchResult
}