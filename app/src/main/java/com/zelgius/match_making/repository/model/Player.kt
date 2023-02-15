package com.zelgius.match_making.repository.model

import com.zelgius.match_making.database.entities.PlayerEntity

data class Player(
    val id: Long = 0,
    val name: String,
    val preference: PlayerPreference = PlayerPreference.None
)

fun Player.toEntity(): PlayerEntity = PlayerEntity(
    if(id == 0L) null else id, name, preference
)

enum class PlayerPreference{
    Single, Double, Break, None
}

data class PlayerWithCount(
    val player: Player,
    val count: Int
)
