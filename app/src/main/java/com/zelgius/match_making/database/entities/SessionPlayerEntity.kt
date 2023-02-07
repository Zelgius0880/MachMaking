package com.zelgius.match_making.database.entities

import androidx.room.ColumnInfo
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Junction
import androidx.room.Relation
import com.zelgius.match_making.repository.model.PlayerPreference

@Entity(
    primaryKeys = ["player_id", "session_id"], tableName = "Session_Player",
    foreignKeys = [
        ForeignKey(SessionEntity::class, parentColumns = ["id"], childColumns = ["session_id"]),
        ForeignKey(PlayerEntity::class, parentColumns = ["id"], childColumns = ["player_id"]),
    ],
    indices = [Index("player_id", "session_id", unique = true), Index("session_id")]
)
data class SessionPlayerEntity(
    @ColumnInfo(name = "player_id")
    val playerId: Long,

    @ColumnInfo(name = "session_id")
    val sessionId: Long,

    @ColumnInfo(name = "preference")
    val preference: PlayerPreference = PlayerPreference.None
)

data class SessionWithPlayersEntity(
    @Relation(
        parentColumn = "session_id",
        entityColumn = "id",
        entity = SessionEntity::class
    )
    val session: SessionEntity,

    @Relation(
        parentColumn = "player_id",
        entityColumn = "id",
        entity = PlayerEntity::class
    )
    val player: PlayerEntity,

    @Embedded
    val item: SessionPlayerEntity,
)