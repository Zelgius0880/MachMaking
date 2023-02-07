package com.zelgius.match_making

import com.zelgius.match_making.database.entities.PlayerEntity
import com.zelgius.match_making.database.entities.SessionEntity
import com.zelgius.match_making.database.entities.SessionPlayerEntity
import com.zelgius.match_making.repository.model.PlayerPreference
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert
import org.junit.Before
import org.junit.Test
import java.time.LocalDate

class PlayerSessionEntityTest : DatabaseTest() {
    private lateinit var players: List<PlayerEntity>
    private lateinit var session: SessionEntity

    @Before
    fun insert() = runBlocking {
        players = insertPlayers()
        session = insertSession(* players.toTypedArray())
    }

    @Test
    @Throws(Exception::class)
    fun createSessionPlayer() = runBlocking {
        val id = session.id
        Assert.assertNotNull(id)
        if (id == null) return@runBlocking

        sessionPlayerDao.flowSessionWithPlayers(id).first().apply {
            assert(map { session }.all { session == it })
        }
            .map { it.player }
            .apply {
                println(this)
                this.containsAll(players)
            }
    }

    @Test
    @Throws(Exception::class)
    fun changingPreference() = runBlocking {
        val player = players.first().copy(preference = PlayerPreference.Single)
        playerDao.update(player)

        playerDao.getRemainingForSessionDate(LocalDate.now().minusDays(1))
            .find { it.id == player.id }
            .let {
                Assert.assertEquals(it?.preference, player.preference)
            }

        sessionPlayerDao.update(
            SessionPlayerEntity(
                player.id!!,
                session.id!!,
                PlayerPreference.Double
            )
        )
        sessionPlayerDao.flowSessionWithPlayers(session.id!!).first()
            .find { it.player.id == player.id }
            .let {
                Assert.assertEquals(it?.item?.preference, PlayerPreference.Double)
            }
    }
}