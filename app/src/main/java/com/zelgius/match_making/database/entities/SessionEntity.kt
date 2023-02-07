package com.zelgius.match_making.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.zelgius.match_making.repository.model.Session
import java.time.LocalDate

@Entity(tableName = "Session")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long? = null,
    val date: LocalDate
)

fun SessionEntity.toModel() = Session(id ?: 0L, date)