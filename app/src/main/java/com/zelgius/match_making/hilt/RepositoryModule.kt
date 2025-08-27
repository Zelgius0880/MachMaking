package com.zelgius.match_making.hilt

import com.zelgius.match_making.data.dao.BreakDao
import com.zelgius.match_making.data.dao.MatchDao
import com.zelgius.match_making.data.dao.PlayerDao
import com.zelgius.match_making.data.dao.SessionDao
import com.zelgius.match_making.data.dao.SessionPlayerDao
import com.zelgius.match_making.data.dao.TeamDao
import com.zelgius.match_making.data.repository.PlayerRepository
import com.zelgius.match_making.data.repository.SessionRepository
import com.zelgius.match_making.data.repository.MatchRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class RepositoryModule {

    @Singleton
    @Provides
    fun playerRepository(playerDao: PlayerDao, sessionDao: SessionDao) = PlayerRepository(playerDao, sessionDao)

    @Singleton
    @Provides
    fun sessionRepository(sessionDao: SessionDao, sessionPlayerDao: SessionPlayerDao) = SessionRepository(sessionDao, sessionPlayerDao)

    @Singleton
    @Provides
    fun matchRepository(matchDao: MatchDao, teamDao: TeamDao, playerDao: PlayerDao, breakDao: BreakDao) = MatchRepository(matchDao, teamDao, playerDao, breakDao)


}
