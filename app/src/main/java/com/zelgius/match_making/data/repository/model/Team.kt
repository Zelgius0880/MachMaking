package com.zelgius.match_making.data.repository.model

import com.zelgius.match_making.data.entities.TeamEntity

data class Team(
    val id: Long = 0,
    val player1: Player,
    val player2: Player?,
    val victory: Boolean? = false
)
fun Team.toEntity() =
    TeamEntity(
        if (id == 0L) null else id,
        player1Id = player1.id,
        player2Id = player2?.id,
        victory
    )

operator fun Team.plus(team: Team) : List<Player?> {
    val (_,player1, player2) = this
    val (_,player3, player4) = team

    return listOf(player1, player2, player3, player4)
}

fun Team.sameAs(team: Team): Boolean{
    return (this.player1 == team.player1 || this.player1 == team.player2)
            && (this.player2 == team.player1 || this.player2 == team.player2)
}