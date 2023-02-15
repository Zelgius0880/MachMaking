package com.zelgius.match_making.repository

import com.zelgius.match_making.database.dao.MatchDao
import com.zelgius.match_making.database.entities.toModel
import com.zelgius.match_making.repository.model.Player
import com.zelgius.match_making.repository.model.PlayerWithCount
import com.zelgius.match_making.repository.model.Session

class MatchRepository(private val matchDao: MatchDao) {
    suspend fun getBreakCounts(session: Session): List<PlayerWithCount> {
        return matchDao.getPlayerBreakCountForSession(session.id).map { it.toModel() }
    }

    suspend fun getSingleCounts(session: Session, players: List<Player>): List<PlayerWithCount> {
        val counts = matchDao.getSingleCounts(session.id, players.map { it.id })
        return players.map { p->
            counts.find { it.playerEntity.id == p.id }?.toModel()?: PlayerWithCount(p, 0)
        }
    }
    suspend fun getTeamCount(session: Session,target: Player, otherPlayers: List<Player>): List<PlayerWithCount> {
        val counts=  matchDao.getTeamCount(session.id, target.id, otherPlayers.map { it.id })
        return otherPlayers.map { p->
            counts.find { it.playerEntity.id == p.id }?.toModel()?: PlayerWithCount(p, 0)
        }
    }
}