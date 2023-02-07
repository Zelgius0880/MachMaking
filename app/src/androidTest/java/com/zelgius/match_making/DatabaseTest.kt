package com.zelgius.match_making

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.zelgius.match_making.database.AppDatabase
import com.zelgius.match_making.database.dao.PlayerDao
import com.zelgius.match_making.database.dao.SessionDao
import com.zelgius.match_making.database.dao.SessionPlayerDao
import com.zelgius.match_making.database.entities.PlayerEntity
import com.zelgius.match_making.database.entities.SessionEntity
import org.junit.After
import org.junit.Before
import java.io.IOException
import java.time.LocalDate

abstract class DatabaseTest {
    protected lateinit var playerDao: PlayerDao
    protected lateinit var sessionDao: SessionDao
    protected lateinit var sessionPlayerDao: SessionPlayerDao
    protected lateinit var db: AppDatabase

    suspend fun insertPlayers(): List<PlayerEntity> {
        return (1..5).map {
            val p = PlayerEntity(name = "Player $it")
            p.copy(id = playerDao.insert(p))
        }
    }

    suspend fun insertSession(vararg players: PlayerEntity) : SessionEntity{
        return SessionEntity(date = LocalDate.now()).let {
            it.copy(id = sessionPlayerDao.linkPlayers(it, *players))
        }
    }

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(
            context, AppDatabase::class.java).build()
        playerDao = db.playerDao()
        sessionDao = db.sessionDao()
        sessionPlayerDao = db.sessionPlayerDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        db.close()
    }

}