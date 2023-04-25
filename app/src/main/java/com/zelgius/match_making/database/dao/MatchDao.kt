package com.zelgius.match_making.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.zelgius.match_making.database.AppDatabase
import com.zelgius.match_making.database.entities.BreakEntity
import com.zelgius.match_making.database.entities.MatchEntity
import com.zelgius.match_making.database.entities.PlayerEntity
import com.zelgius.match_making.database.entities.PlayerWithCountEntity
import com.zelgius.match_making.database.entities.TeamEntity

@Dao
abstract class MatchDao(db: AppDatabase) {
    private val teamDao = db.teamDao()
    private val breakDao = db.breakDao()

    @Query(
        """
        SELECT p.id, p.name, p.deleted, sp.preference, COUNT(b.id) AS count FROM Player p
        JOIN Session_Player sp ON sp.player_id = p.id
        JOIN Session s ON s.id = sp.session_id
        JOIN 'Match' m ON m.session_id = s.id
        JOIN Break b ON b.match_id = m.id
        WHERE s.id = :sessionId GROUP BY p.id
    """
    )
    abstract suspend fun getPlayerBreakCountForSession(sessionId: Long): List<PlayerWithCountEntity>

    @Query(
        """
        SELECT  p.id, p.name, p.deleted, sp.preference, COUNT(m.id) AS count FROM Player p
        JOIN Session_Player sp ON sp.player_id = p.id
        JOIN Session s ON s.id = sp.session_id
        JOIN 'Match' m ON m.session_id = s.id
        JOIN Team t1 ON m.team_1_id = t1.id
        JOIN Team t2 ON m.team_2_id = t2.id
        WHERE s.id = :sessionId AND p.id IN (:playerIds) AND (t1.player_2_id == NULL OR t2.player_2_id == NULL)
        GROUP BY p.id
    """
    )
    abstract suspend fun getSingleCounts(
        sessionId: Long,
        playerIds: List<Long>
    ): List<PlayerWithCountEntity>

    @Query(
        """
        SELECT p.*, COUNT(t.id) AS count FROM Player p
        JOIN Session_Player sp ON sp.player_id = p.id
        JOIN Session s ON s.id = sp.session_id
        JOIN 'Match' m ON m.session_id = s.id
        JOIN Team t ON m.team_1_id = t.id
        WHERE s.id = :sessionId AND p.id = :player AND sp.player_id IN (:playerIds) AND (t.player_1_id = :player OR t.player_2_id = :player)
        GROUP BY p.id
    """
    )
    abstract suspend fun getTeamCount(
        sessionId: Long,
        player: Long,
        playerIds: List<Long>
    ): List<PlayerWithCountEntity>

    @Query("SELECT * FROM `Match` WHERE session_id = :sessionId AND finished != 1 ORDER BY id DESC")
    abstract suspend fun getCurrentBySessionId(sessionId: Long): List<MatchEntity>

    @Insert
    abstract suspend fun insert(matchEntity: MatchEntity): Long

    @Update
    abstract suspend fun update(matchEntity: MatchEntity)

    @Transaction
    open suspend fun saveMatch(
        session: Long,
        team1: TeamEntity,
        team2: TeamEntity,
        breaks: List<PlayerEntity>
    ): MatchEntity {
        val team1Id = teamDao.insert(team1)
        val team2Id = teamDao.insert(team2)

        val newId = insert(MatchEntity(team1Id = team1Id, team2Id = team2Id, sessionId = session))

        breaks.mapNotNull { it.id }.forEach {
            breakDao.insert(BreakEntity(playerId = it, matchId = newId))
        }

        return MatchEntity(newId, team1Id, team2Id, session)
    }
}