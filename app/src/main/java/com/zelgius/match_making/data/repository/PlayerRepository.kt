package com.zelgius.match_making.data.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.zelgius.match_making.data.dao.PlayerDao
import com.zelgius.match_making.data.dao.SessionDao
import com.zelgius.match_making.data.entities.toModel
import com.zelgius.match_making.data.repository.model.Player
import com.zelgius.match_making.data.repository.model.Session
import com.zelgius.match_making.data.repository.model.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class PlayerRepository(private val playerDao: PlayerDao, private val sessionDao: SessionDao) {

    suspend fun insert(player: Player): Player {
        return player.copy(id = playerDao.insert(player.toEntity()))
    }

    suspend fun getNotDeleted(): List<Player> {
        return playerDao.getNotDeleted().map { it.toModel() }
    }

    suspend fun playerExists(name: String): Boolean {
        return playerDao.findByName(name) != null
    }

    fun pagingDataForDate(date: LocalDate): Flow<PagingData<Player>> {
        return Pager(PagingConfig(pageSize = 10)) {
            playerDao.pagingSourceWithDate(date)
        }.flow.map { it.map { p -> p.toModel() } }
    }

    suspend fun getForDate(date: LocalDate): List<Player> {
        return playerDao.getWithDate(date).map { p -> p.toModel() }
    }

    fun remainsPlayersForDate(date: LocalDate): Flow<Boolean> {
        return playerDao.flowPlayerCountForSessionDate(date).map {
            it > 0
        }
    }

    fun remainingPlayersForDate(date: LocalDate): Flow<PagingData<Player>> {
        return Pager(PagingConfig(pageSize = 10)) {
            playerDao.pagingSourceRemainingForSessionDatePagingSource(date)
        }.flow
            .map { it.map { p -> p.toModel() } }
    }

    fun playerNotDeleted(): Flow<PagingData<Player>> {
        return Pager(PagingConfig(pageSize = 10)) {
            playerDao.pagingSourceAllNotDeleted()
        }.flow
            .map { it.map { p -> p.toModel() } }
    }

    suspend fun updatePlayer(player: Player, deleted: Boolean = false) {
        playerDao.update(player.toEntity().copy(deleted = deleted))
    }


    suspend fun getBySession(session: Session): List<Player> {
        return playerDao.getBySession(session.id).map {
            it.toModel()
        }
    }
}

