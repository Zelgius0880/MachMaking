package com.zelgius.match_making.data

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.zelgius.match_making.data.dao.BreakDao
import com.zelgius.match_making.data.dao.MatchDao
import com.zelgius.match_making.data.dao.PlayerDao
import com.zelgius.match_making.data.dao.SessionDao
import com.zelgius.match_making.data.dao.SessionPlayerDao
import com.zelgius.match_making.data.dao.TeamDao
import com.zelgius.match_making.data.entities.BreakEntity
import com.zelgius.match_making.data.entities.MatchEntity
import com.zelgius.match_making.data.entities.PlayerEntity
import com.zelgius.match_making.data.entities.SessionEntity
import com.zelgius.match_making.data.entities.SessionPlayerEntity
import com.zelgius.match_making.data.entities.TeamEntity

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