package com.zelgius.match_making.database.dao

import androidx.room.Dao
import androidx.room.Query
import com.zelgius.match_making.database.entities.PlayerWithCountEntity
import com.zelgius.match_making.repository.model.Player

@Dao
interface MatchDao {

    @Query("""
        SELECT p.*, COUNT(b.id) AS count FROM Player p
        JOIN Session_Player sp ON sp.player_id = p.id
        JOIN Session s ON s.id = sp.session_id
        JOIN 'Match' m ON m.session_id = s.id
        JOIN Break b ON b.match_id = m.id
        WHERE s.id = :sessionId GROUP BY p.id
    """)
    suspend fun getPlayerBreakCountForSession(sessionId: Long): List<PlayerWithCountEntity>

    @Query("""
        SELECT p.*, COUNT(m.id) AS count FROM Player p
        JOIN Session_Player sp ON sp.player_id = p.id
        JOIN Session s ON s.id = sp.session_id
        JOIN 'Match' m ON m.session_id = s.id
        JOIN Team t1 ON m.team_1_id = t1.id
        JOIN Team t2 ON m.team_2_id = t2.id
        WHERE s.id = :sessionId AND p.id IN (:playerIds) AND (t1.player_2_id == NULL OR t2.player_2_id == NULL)
        GROUP BY p.id
    """)
    suspend fun getSingleCounts(sessionId: Long, playerIds: List<Long>): List<PlayerWithCountEntity>

    @Query("""
        SELECT p.*, COUNT(t.id) AS count FROM Player p
        JOIN Session_Player sp ON sp.player_id = p.id
        JOIN Session s ON s.id = sp.session_id
        JOIN 'Match' m ON m.session_id = s.id
        JOIN Team t ON m.team_1_id = t.id
        WHERE s.id = :sessionId AND p.id = :player AND sp.player_id IN (:playerIds) AND (t.player_1_id = :player OR t.player_2_id = :player)
        GROUP BY p.id
    """)
    suspend fun getTeamCount(sessionId: Long, player: Long, playerIds: List<Long>): List<PlayerWithCountEntity>
}