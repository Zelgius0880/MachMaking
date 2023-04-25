package com.zelgius.match_making.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "Match",
    foreignKeys = [
        ForeignKey(TeamEntity::class, ["id"], ["team_1_id"]),
        ForeignKey(TeamEntity::class, ["id"], ["team_2_id"]),
        ForeignKey(SessionEntity::class, ["id"], ["session_id"])
    ],
    indices = [Index("team_1_id"), Index("team_2_id"), Index("session_id")]
)
data class MatchEntity(
    @PrimaryKey
    val id: Long? = null,
    @ColumnInfo(name = "team_1_id")
    val team1Id: Long,
    @ColumnInfo(name = "team_2_id")
    val team2Id: Long,
    @ColumnInfo(name = "session_id")
    val sessionId: Long,
    val finished: Boolean = false
)