package com.zelgius.match_making.repository

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.paging.map
import com.zelgius.match_making.database.dao.PlayerDao
import com.zelgius.match_making.database.dao.SessionDao
import com.zelgius.match_making.database.entities.toModel
import com.zelgius.match_making.repository.model.Player
import com.zelgius.match_making.repository.model.toEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class PlayerRepository(private val playerDao: PlayerDao) {

    suspend fun insert(player: Player): Player {
        return player.copy(id = playerDao.insert(player.toEntity()))
    }

    suspend fun playerExists(name: String): Boolean {
        return playerDao.findByName(name) != null
    }

    fun getForDate(date: LocalDate) : Flow<PagingData<Player>> {
        return Pager(PagingConfig(pageSize = 10)) {
            playerDao.pagingSourceWithDate(date)
        }.flow.map { it.map { p -> p.toModel() } }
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

    val playersPagingData: Flow<PagingData<Player>> = Pager(PagingConfig(pageSize = 10)) {
        playerDao.pagingSourceAll()
    }.flow.map { it.map { p -> p.toModel() } }
}