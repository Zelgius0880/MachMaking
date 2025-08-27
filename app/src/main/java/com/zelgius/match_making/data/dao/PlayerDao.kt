package com.zelgius.match_making.data.dao

import androidx.paging.PagingSource
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.zelgius.match_making.data.entities.PlayerEntity
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

@Dao
interface PlayerDao {

    @Insert
    suspend fun insert(player: PlayerEntity): Long

    @Update
    suspend fun update(vararg player: PlayerEntity): Int

    @Query("SELECT COUNT(*) FROM Player")
    fun flowPlayerCount(): Flow<Int>

    @Query("SELECT * FROM Player")
    fun pagingSourceAll(): PagingSource<Int, PlayerEntity>

    @Query("SELECT * FROM Player WHERE NOT deleted")
    fun pagingSourceAllNotDeleted(): PagingSource<Int, PlayerEntity>

    @Query("SELECT * FROM Player WHERE id = :id")
    suspend fun get(id: Long): PlayerEntity

    @Query("SELECT * FROM Player WHERE NOT deleted")
    suspend fun getNotDeleted(): List<PlayerEntity>


    @Query(
        """
            SELECT COUNT(DISTINCT Player.id) FROM Player
            LEFT JOIN  Session s ON s.date = :date
            LEFT JOIN Session_Player sp ON sp.player_id = Player.id  AND sp.session_id = s.id
            WHERE sp.player_id IS NULL OR s.id IS NULL AND NOT deleted
    """
    )
    fun flowPlayerCountForSessionDate(date: LocalDate): Flow<Int>

    @Query(
        """
            SELECT Player.id, Player.name, Player.deleted, CASE WHEN sp.preference IS NULL THEN Player.preference ELSE sp.preference END AS preference FROM Player
            LEFT JOIN  Session s ON s.date = :date
            LEFT JOIN Session_Player sp ON sp.player_id = Player.id  AND sp.session_id = s.id
            WHERE sp.player_id IS NULL OR s.id  IS NULL  AND NOT deleted
            ORDER BY Player.name
    """
    )
    fun pagingSourceRemainingForSessionDatePagingSource(date: LocalDate): PagingSource<Int, PlayerEntity>


    @Query(
        """
            SELECT Player.id, Player.name, Player.deleted, CASE WHEN sp.preference IS NULL THEN Player.preference ELSE sp.preference END AS preference FROM Player
            LEFT JOIN  Session s ON s.date = :date
            LEFT JOIN Session_Player sp ON sp.player_id = Player.id  AND sp.session_id = s.id
            WHERE sp.player_id IS NULL OR s.id  IS NULL AND NOT deleted
            """
    )
    suspend fun getRemainingForSessionDate(date: LocalDate): List<PlayerEntity>

    @Query(
        """SELECT  Player.id, Player.name, Player.deleted, sp.preference FROM Player 
            JOIN Session_Player sp ON sp.player_id = Player.id 
            JOIN Session s ON sp.session_id = s.id 
            WHERE s.date = :date AND NOT Player.deleted
            ORDER BY Player.name
        """
    )
    fun pagingSourceWithDate(date: LocalDate): PagingSource<Int, PlayerEntity>

    @Query(
        """SELECT  Player.id, Player.name, Player.deleted, sp.preference FROM Player 
            JOIN Session_Player sp ON sp.player_id = Player.id 
            JOIN Session s ON sp.session_id = s.id 
            WHERE s.date = :date AND NOT deleted"""
    )
    suspend fun getWithDate(date: LocalDate): List<PlayerEntity>

    @Query(
        """SELECT  Player.id, Player.name, Player.deleted, sp.preference FROM Player 
            JOIN Session_Player sp ON sp.player_id = Player.id 
            WHERE sp.session_id = :sessionId AND NOT deleted"""
    )
    suspend fun getBySession(sessionId: Long): List<PlayerEntity>

    @Query("SELECT * FROM Player WHERE name = :name AND deleted = 0")
    suspend fun findByName(name: String): PlayerEntity?

    @Query("UPDATE Player SET deleted = 1 WHERE id = :playerId")
    suspend fun delete(playerId: Long)
}