package com.nonogram.di

import com.nonogram.data.repository.ChallengeRepositoryImpl
import com.nonogram.data.repository.GameRepositoryImpl
import com.nonogram.data.repository.PreferencesRepositoryImpl
import com.nonogram.data.repository.ProgressionRepositoryImpl
import com.nonogram.domain.repository.ChallengeRepository
import com.nonogram.domain.repository.GameRepository
import com.nonogram.domain.repository.PreferencesRepository
import com.nonogram.domain.repository.ProgressionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds @Singleton abstract fun bindGameRepository(impl: GameRepositoryImpl): GameRepository
    @Binds @Singleton abstract fun bindChallengeRepository(impl: ChallengeRepositoryImpl): ChallengeRepository
    @Binds @Singleton abstract fun bindProgressionRepository(impl: ProgressionRepositoryImpl): ProgressionRepository
    @Binds @Singleton abstract fun bindPreferencesRepository(impl: PreferencesRepositoryImpl): PreferencesRepository
}
