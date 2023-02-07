package com.zelgius.match_making.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.zelgius.match_making.database.entities.SessionEntity
import com.zelgius.match_making.repository.model.Session
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface SessionDao {

    @Insert
    suspend fun insert(session: SessionEntity): Long

    @Query("SELECT * FROM Session WHERE date = :date")
    suspend fun getWithDate(date: LocalDate): List<Session>

    @Query("SELECT * FROM Session WHERE date = :date")
    fun flowWithDate(date: LocalDate): Flow<List<Session>>
}