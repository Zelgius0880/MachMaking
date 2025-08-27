package com.zelgius.match_making.data.entities

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.zelgius.match_making.data.repository.model.Player
import com.zelgius.match_making.data.repository.model.PlayerPreference
import com.zelgius.match_making.data.repository.model.PlayerWithCount

@Entity(tableName = "Player")
data class PlayerEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long? = null,
    val name: String,
    val preference: PlayerPreference = PlayerPreference.None,
    val deleted: Boolean = false
)

fun PlayerEntity.toModel(): Player = Player(id ?: 0, name, preference, deleted)

data class PlayerWithCountEntity(
    @Embedded
    val playerEntity: PlayerEntity,
    val count: Int
)

fun PlayerWithCountEntity.toModel(): PlayerWithCount = PlayerWithCount(playerEntity.toModel(), count)