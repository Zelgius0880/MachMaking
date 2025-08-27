package com.zelgius.match_making.data.repository

import com.zelgius.match_making.data.dao.SessionDao
import com.zelgius.match_making.data.dao.SessionPlayerDao
import com.zelgius.match_making.data.entities.SessionPlayerEntity
import com.zelgius.match_making.data.entities.SessionWithPlayersEntity
import com.zelgius.match_making.data.entities.toModel
import com.zelgius.match_making.data.repository.model.Player
import com.zelgius.match_making.data.repository.model.PlayerPreference
import com.zelgius.match_making.data.repository.model.Session
import com.zelgius.match_making.data.repository.model.SessionWithPlayers
import com.zelgius.match_making.data.repository.model.toEntity
import java.time.LocalDate

class SessionRepository(private val sessionDao: SessionDao, private val sessionPlayerDao: SessionPlayerDao) {

    suspend fun link(session: Session, vararg players: Player): Session {
        return sessionPlayerDao.linkPlayers(
            session.toEntity(),
            * players.map { it.toEntity() }.toTypedArray()
        ).let {
            session.copy(id = it)
        }
    }

    suspend fun link(date: LocalDate, vararg players: Player): Session {
        val session = sessionDao.getWithDate(date).firstOrNull() ?: Session(date = date)
        println(session)
        return link(session, *players)
    }

    suspend fun currentSession(date: LocalDate = LocalDate.now()): Session?
    = sessionDao.getWithDate(date).firstOrNull()

    suspend fun unlink(date: LocalDate, vararg players: Player) {
        val session = sessionDao.getWithDate(date).firstOrNull() ?: Session(date = date)
        sessionPlayerDao.unlinkPlayers(session.toEntity(), *players.map { it.toEntity() }.toTypedArray())
    }

    suspend fun updatePreference(date: LocalDate, player: Player, preference: PlayerPreference) {
        val session = sessionDao.getWithDate(date).firstOrNull() ?: return

        sessionPlayerDao.update(SessionPlayerEntity(playerId = player.id, sessionId = session.id, preference))
    }

    private fun List<SessionWithPlayersEntity>.toModel(): List<SessionWithPlayers> =
        groupBy { it.session }
            .map { (session, playerSessions) ->
                SessionWithPlayers(session.toModel(), playerSessions.map {
                    it.player.copy(preference = it.item.preference).toModel()
                })
            }
}