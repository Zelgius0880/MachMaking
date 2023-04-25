package com.zelgius.match_making.database

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.zelgius.match_making.database.dao.BreakDao
import com.zelgius.match_making.database.dao.MatchDao
import com.zelgius.match_making.database.dao.PlayerDao
import com.zelgius.match_making.database.dao.SessionDao
import com.zelgius.match_making.database.dao.SessionPlayerDao
import com.zelgius.match_making.database.dao.TeamDao
import com.zelgius.match_making.database.entities.BreakEntity
import com.zelgius.match_making.database.entities.MatchEntity
import com.zelgius.match_making.database.entities.PlayerEntity
import com.zelgius.match_making.database.entities.SessionEntity
import com.zelgius.match_making.database.entities.SessionPlayerEntity
import com.zelgius.match_making.database.entities.TeamEntity

@Database(
    entities = [PlayerEntity::class, SessionEntity::class, SessionPlayerEntity::class, BreakEntity::class, MatchEntity::class, TeamEntity::class],
    version = 1
)
@TypeConverters(LocalDateConverter::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun playerDao() : PlayerDao
    abstract fun sessionDao() : SessionDao
    abstract fun sessionPlayerDao() : SessionPlayerDao
    abstract fun matchDao() : MatchDao
    abstract fun teamDao() : TeamDao
    abstract fun breakDao() : BreakDao
}