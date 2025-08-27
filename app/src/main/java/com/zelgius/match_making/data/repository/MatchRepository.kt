package com.zelgius.match_making.data.repository

import com.zelgius.match_making.data.dao.BreakDao
import com.zelgius.match_making.data.dao.MatchDao
import com.zelgius.match_making.data.dao.PlayerDao
import com.zelgius.match_making.data.dao.TeamDao
import com.zelgius.match_making.data.entities.MatchEntity
import com.zelgius.match_making.data.entities.TeamEntity
import com.zelgius.match_making.data.entities.toModel
import com.zelgius.match_making.data.repository.model.Match
import com.zelgius.match_making.data.repository.model.Player
import com.zelgius.match_making.data.repository.model.PlayerWithCount
import com.zelgius.match_making.data.repository.model.Session
import com.zelgius.match_making.data.repository.model.Team
import com.zelgius.match_making.data.repository.model.toEntity

class MatchRepository(
    private val matchDao: MatchDao,
    private val teamDao: TeamDao,
    private val playerDao: PlayerDao,
    private val breakDao: BreakDao
) {
    suspend fun getBreakCounts(session: Session): List<PlayerWithCount> {
        return matchDao.getPlayerBreakCountForSession(session.id).map { it.toModel() }
    }

    suspend fun getSingleCounts(session: Session, players: List<Player>): List<PlayerWithCount> {
        val counts = matchDao.getSingleCounts(session.id, players.map { it.id })
        return players.map { p ->
            counts.find { it.playerEntity.id == p.id }?.toModel() ?: PlayerWithCount(p, 0)
        }
    }

    suspend fun getTeamCount(
        session: Session,
        target: Player,
        otherPlayers: List<Player>
    ): List<PlayerWithCount> {
        val counts = matchDao.getTeamCount(session.id, target.id, otherPlayers.map { it.id })
        return otherPlayers.map { p ->
            counts.find { it.playerEntity.id == p.id }?.toModel() ?: PlayerWithCount(p, 0)
        }
    }

    suspend fun saveMatch(session: Session, match: Match, breaks: List<Player>): Match {
        val savedMatch = matchDao.saveMatch(
            session.id,
            match.team1.toEntity(),
            match.team2.toEntity(),
            breaks.map { it.toEntity() }
        )

        return Match(
            savedMatch.id ?: 0L,
            team1 = match.team1.copy(id = savedMatch.team1Id),
            team2 = match.team2.copy(id = savedMatch.team2Id)
        )
    }

    suspend fun getCurrentMatchForSession(session: Session): List<Match> {
        return matchDao.getCurrentBySessionId(session.id).map {
            it.toModel()
        }
    }

    private suspend fun MatchEntity.toModel(): Match {
        return Match(
            id = id ?: 0L,
            team1 = teamDao.get(team1Id).toModel(),
            team2 = teamDao.get(team2Id).toModel(),
            finished = finished
        )
    }

    private suspend fun TeamEntity.toModel(): Team {
        return Team(
            id = id ?: 0L,
            player1 = playerDao.get(player1Id).toModel(),
            player2 = player2Id?.let {
                playerDao.get(it)
            }?.toModel(),
            victory = victory
        )
    }

    suspend fun update(team: Team) {
        teamDao.update(team.toEntity())
    }

    suspend fun update(match: Match, session: Session) {
        matchDao.update(match.toEntity(session))
    }

    suspend fun getBreaks(matchId: Long) : List<Player> {
        return breakDao.getByMatchId(matchId).map { it.toModel() }
    }
}