package com.zelgius.match_making.repository

import com.zelgius.match_making.database.dao.SessionDao
import com.zelgius.match_making.database.dao.SessionPlayerDao
import com.zelgius.match_making.database.entities.SessionPlayerEntity
import com.zelgius.match_making.database.entities.SessionWithPlayersEntity
import com.zelgius.match_making.database.entities.toModel
import com.zelgius.match_making.repository.model.Player
import com.zelgius.match_making.repository.model.PlayerPreference
import com.zelgius.match_making.repository.model.Session
import com.zelgius.match_making.repository.model.SessionWithPlayers
import com.zelgius.match_making.repository.model.toEntity
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapMerge
import kotlinx.coroutines.flow.map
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

    suspend fun unlink(date: LocalDate, vararg players: Player) {
        val session = sessionDao.getWithDate(date).firstOrNull() ?: Session(date = date)
        sessionPlayerDao.unlinkPlayers(session.toEntity(), *players.map { it.toEntity() }.toTypedArray())
    }

    suspend fun updatePreference(date: LocalDate, player: Player, preference: PlayerPreference) {
        val session = sessionDao.getWithDate(date).firstOrNull() ?: return

        sessionPlayerDao.update(SessionPlayerEntity(playerId = player.id, sessionId = session.id, preference))
    }

    @OptIn(FlowPreview::class)
    fun getSessionFlow(date: LocalDate): Flow<List<SessionWithPlayers>> {
        return sessionDao.flowWithDate(date).flatMapMerge { list ->
            list.firstOrNull()?.let {
                sessionPlayerDao.flowSessionWithPlayers(list.first().id).map { it.toModel()  }
            }?: emptyFlow()
        }
    }

    private fun List<SessionWithPlayersEntity>.toModel(): List<SessionWithPlayers> =
        groupBy { it.session }
            .map { (session, playerSessions) ->
                SessionWithPlayers(session.toModel(), playerSessions.map {
                    it.player.copy(preference = it.item.preference).toModel()
                })
            }
}