package com.zelgius.match_making

import com.zelgius.match_making.database.entities.PlayerEntity
import com.zelgius.match_making.database.entities.SessionEntity
import com.zelgius.match_making.database.entities.SessionPlayerEntity
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

class NotLinkedPlayerTest : DatabaseTest() {
    private lateinit var players: List<PlayerEntity>
    private lateinit var linkedUsers: List<PlayerEntity>
    private lateinit var session1: SessionEntity
    private lateinit var session2: SessionEntity
    private lateinit var linkedUsers3: List<PlayerEntity>
    private lateinit var session3: SessionEntity
    private lateinit var session4: SessionEntity

    @Before
    fun before() {
        runBlocking {
            players = insertPlayers()
            session1 = SessionEntity(date = LocalDate.now()).let {
                it.copy(id = sessionDao.insert(it))
            }

            session2 = SessionEntity(date = LocalDate.now().minusDays(1)).let {
                it.copy(id = sessionDao.insert(it))
            }

            session3 = SessionEntity(date = LocalDate.now().minusDays(2)).let {
                it.copy(id = sessionDao.insert(it))
            }

            session4 = SessionEntity(date = LocalDate.now().minusDays(3)).let {
                it.copy(id = sessionDao.insert(it))
            }

            linkedUsers = players.subList(0, 3)
            linkedUsers3 = players.subList(0, 2)
            sessionPlayerDao.linkPlayers(session1, *linkedUsers.toTypedArray())
            sessionPlayerDao.linkPlayers(session3, *linkedUsers3.toTypedArray())
            sessionPlayerDao.linkPlayers(session4, * players.toTypedArray())
        }
    }

    @Test
    @Throws(Exception::class)
    fun testList() = runBlocking {
        Assert.assertTrue(
            (players - linkedUsers.toSet()).containsAll(
                playerDao.getRemainingForSessionDate(session1.date).apply {
                    println(this)
                }
            )
        )

        // Session 2
        Assert.assertTrue(
            (players).containsAll(
                playerDao.getRemainingForSessionDate(session2.date).apply {
                    println(this)
                }
            )
        )

        // Session 3
        Assert.assertTrue(
            (players - linkedUsers3.toSet()).containsAll(
                playerDao.getRemainingForSessionDate(session3.date).apply {
                    println(this)
                }
            )
        )

        // Not session
        Assert.assertTrue(
            (players).containsAll(
                playerDao.getRemainingForSessionDate(LocalDate.now().minusDays(15)).apply {
                    println(this)
                }
            )
        )
    }

    @Test
    @Throws(Exception::class)
    fun testCount() = runBlocking {
        Assert.assertEquals(
            players.size - linkedUsers.size,
            playerDao.flowPlayerCountForSessionDate(session1.date).first().apply {
                println(this)
            }
        )

        // Session 2
        Assert.assertEquals(
            players.size,
            playerDao.flowPlayerCountForSessionDate(session2.date).first().apply {
                println(this)
            }
        )

        // Session 3
        Assert.assertEquals(
            players.size - linkedUsers3.size,
            playerDao.flowPlayerCountForSessionDate(session3.date).first().apply {
                println(this)
            }
        )

        //No Session
        Assert.assertEquals(
            players.size,
            playerDao.flowPlayerCountForSessionDate(LocalDate.now().minusDays(15)).first().apply {
                println(this)
            }
        )
    }
}