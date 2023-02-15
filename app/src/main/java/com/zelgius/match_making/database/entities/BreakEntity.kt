package com.zelgius.match_making.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "Break",
    foreignKeys = [
        ForeignKey(PlayerEntity::class, ["id"], ["player_id"]),
        ForeignKey(MatchEntity::class, ["id"], ["match_id"])
    ],
    indices = [Index("player_id"), Index("match_id")]
)
data class BreakEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long? = null,

    @ColumnInfo(name = "player_id")
    val playerId: Long,

    @ColumnInfo(name = "match_id")
    val matchId: Long
)
