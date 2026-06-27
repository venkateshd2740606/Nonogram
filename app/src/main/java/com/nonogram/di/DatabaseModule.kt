package com.nonogram.di

import android.content.Context
import androidx.room.Room
import com.nonogram.data.local.database.NonogramDatabase
import com.nonogram.data.local.database.dao.AchievementDao
import com.nonogram.data.local.database.dao.ChallengeDao
import com.nonogram.data.local.database.dao.EconomyDao
import com.nonogram.data.local.database.dao.GameDao
import com.nonogram.data.local.database.dao.ProfileDao
import com.nonogram.data.local.database.dao.StatsDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): NonogramDatabase =
        Room.databaseBuilder(context, NonogramDatabase::class.java, "nonogram.db")
            .fallbackToDestructiveMigration()
            .build()

    @Provides fun provideGameDao(db: NonogramDatabase): GameDao = db.gameDao()
    @Provides fun provideStatsDao(db: NonogramDatabase): StatsDao = db.statsDao()
    @Provides fun provideAchievementDao(db: NonogramDatabase): AchievementDao = db.achievementDao()
    @Provides fun provideChallengeDao(db: NonogramDatabase): ChallengeDao = db.challengeDao()
    @Provides fun provideEconomyDao(db: NonogramDatabase): EconomyDao = db.economyDao()
    @Provides fun provideProfileDao(db: NonogramDatabase): ProfileDao = db.profileDao()
}
