package com.zelgius.match_making.data.repository.model

import com.zelgius.match_making.data.entities.MatchEntity

data class Match(
    val id: Long = 0,
    val team1: Team,
    val team2: Team,
    val finished: Boolean = false
    )

fun Match.toEntity(session: Session) = MatchEntity(
    id = id,
    team2Id = team2.id,
    team1Id = team1.id,
    finished = finished,
    sessionId = session.id
)
