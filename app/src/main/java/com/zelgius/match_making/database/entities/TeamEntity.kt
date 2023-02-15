package com.zelgius.match_making.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "Team",
    foreignKeys = [
        ForeignKey(PlayerEntity::class, parentColumns = ["id"], childColumns = ["player_1_id"]),
        ForeignKey(PlayerEntity::class, parentColumns = ["id"], childColumns = ["player_2_id"])
    ],
    indices = [Index("player_1_id"), Index("player_2_id")]
)
data class TeamEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long? = null,

    @ColumnInfo("player_1_id")
    val player1Id: Long,

    @ColumnInfo("player_2_id")
    val player2Id: Long?,

    val victory: Boolean?
)
