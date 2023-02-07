package com.zelgius.match_making.database.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.zelgius.match_making.repository.model.Player
import com.zelgius.match_making.repository.model.PlayerPreference

@Entity(tableName = "Player")
data class PlayerEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long? = null,
    val name: String,
    val preference: PlayerPreference = PlayerPreference.None,
    val deleted: Boolean = false
)

fun PlayerEntity.toModel(): Player = Player(id ?: 0, name, preference)