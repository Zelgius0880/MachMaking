package com.zelgius.match_making.hilt

import android.content.Context
import androidx.room.Room
import com.zelgius.match_making.database.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
class DatabaseModule {
    @Singleton
    @Provides
    fun appDatabase(@ApplicationContext context: Context): AppDatabase = Room.databaseBuilder(
        context,
        AppDatabase::class.java,
        "match_making.db"
    ).build()

    @Singleton
    @Provides
    fun playerDao(appDatabase: AppDatabase) = appDatabase.playerDao()

    @Singleton
    @Provides
    fun sessionDao(appDatabase: AppDatabase) = appDatabase.sessionDao()

    @Singleton
    @Provides
    fun sessionPlayerDao(appDatabase: AppDatabase) = appDatabase.sessionPlayerDao()

    @Singleton
    @Provides
    fun matchDao(appDatabase: AppDatabase) = appDatabase.matchDao()
    @Singleton
    @Provides
    fun teamDao(appDatabase: AppDatabase) = appDatabase.teamDao()
    @Singleton
    @Provides
    fun breakDao(appDatabase: AppDatabase) = appDatabase.breakDao()
}