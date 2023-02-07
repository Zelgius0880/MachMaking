package com.zelgius.match_making.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.zelgius.match_making.database.AppDatabase
import com.zelgius.match_making.database.entities.PlayerEntity
import com.zelgius.match_making.database.entities.SessionEntity
import com.zelgius.match_making.database.entities.SessionPlayerEntity
import com.zelgius.match_making.database.entities.SessionWithPlayersEntity
import kotlinx.coroutines.flow.Flow

@Dao
abstract class SessionPlayerDao(database: AppDatabase) {
    private val sessionDao: SessionDao = database.sessionDao()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insert(sp: SessionPlayerEntity)

    @Update
    abstract suspend fun update(vararg player: SessionPlayerEntity): Int

    @Delete
    abstract suspend fun delete(player: SessionPlayerEntity)

    @Transaction
    @Query("SELECT * FROM Session_Player WHERE session_id = :id")
    abstract fun flowSessionWithPlayers(id: Long): Flow<List<SessionWithPlayersEntity>>

    suspend fun linkPlayers(session: SessionEntity, vararg players: PlayerEntity): Long {
        val id = session.id ?: kotlin.run { sessionDao.insert(session) }

        players.forEach {p ->
            p.id?.let {
                insert(SessionPlayerEntity(it, id, p.preference))
                println(SessionPlayerEntity(it, id, p.preference))
            }
        }

        return id
    }

    suspend fun unlinkPlayers(session: SessionEntity, vararg players: PlayerEntity) {
        val id = session.id ?: return

        players.forEach { p ->
            p.id?.let {
                delete(SessionPlayerEntity(playerId = it, sessionId = id))
                println(SessionPlayerEntity(it, id))
            }
        }
    }
}