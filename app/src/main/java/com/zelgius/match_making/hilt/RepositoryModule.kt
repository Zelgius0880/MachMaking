package com.zelgius.match_making.hilt

import com.zelgius.match_making.database.dao.PlayerDao
import com.zelgius.match_making.database.dao.SessionDao
import com.zelgius.match_making.database.dao.SessionPlayerDao
import com.zelgius.match_making.repository.PlayerRepository
import com.zelgius.match_making.repository.SessionRepository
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
    fun playerRepository(playerDao: PlayerDao) = PlayerRepository(playerDao)

    @Singleton
    @Provides
    fun sessionRepository(sessionDao: SessionDao, sessionPlayerDao: SessionPlayerDao) = SessionRepository(sessionDao, sessionPlayerDao)
}
