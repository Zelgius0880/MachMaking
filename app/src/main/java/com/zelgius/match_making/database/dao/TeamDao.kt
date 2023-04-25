package com.zelgius.match_making.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.zelgius.match_making.database.entities.TeamEntity

@Dao
interface TeamDao {
    @Insert
    suspend fun insert(teamEntity: TeamEntity): Long

    @Update
    suspend fun update(teamEntity: TeamEntity)

    @Query("SELECT * FROM Team WHERE id = :id")
    suspend fun get(id: Long): TeamEntity
}