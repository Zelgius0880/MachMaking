package com.zelgius.match_making.data.repository.model

import com.zelgius.match_making.data.entities.PlayerEntity

data class Player(
    val id: Long = 0,
    val name: String,
    val preference: PlayerPreference = PlayerPreference.None,
    val deleted: Boolean = false,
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
