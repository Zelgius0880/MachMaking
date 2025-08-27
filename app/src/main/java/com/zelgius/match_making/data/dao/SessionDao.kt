package com.zelgius.match_making.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.zelgius.match_making.data.entities.SessionEntity
import com.zelgius.match_making.data.repository.model.Session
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