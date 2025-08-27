package com.zelgius.match_making.data.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.zelgius.match_making.data.repository.model.Session
import java.time.LocalDate

@Entity(tableName = "Session")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long? = null,
    val date: LocalDate
)

fun SessionEntity.toModel() = Session(id ?: 0L, date)