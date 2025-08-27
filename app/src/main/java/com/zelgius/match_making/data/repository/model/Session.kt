package com.zelgius.match_making.data.repository.model

import com.zelgius.match_making.data.entities.SessionEntity
import java.time.LocalDate

data class Session(val id: Long = 0L, val date: LocalDate)

fun Session.toEntity() = SessionEntity(if(id == 0L) null else id, date)

data class SessionWithPlayers(
    val session: Session,
    val players: List<Player>
)