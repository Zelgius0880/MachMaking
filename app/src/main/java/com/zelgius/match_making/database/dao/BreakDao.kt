package com.zelgius.match_making.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.zelgius.match_making.database.entities.BreakEntity
import com.zelgius.match_making.database.entities.PlayerEntity

@Dao
interface BreakDao {

    @Insert
    suspend fun insert(breakEntity: BreakEntity): Long

    @Query("""
        SELECT p.* FROM Player p 
        JOIN Break b ON b.player_id = p.id
        WHERE b.match_id = :matchId
    """)
    suspend fun getByMatchId(matchId: Long): List<PlayerEntity>
}