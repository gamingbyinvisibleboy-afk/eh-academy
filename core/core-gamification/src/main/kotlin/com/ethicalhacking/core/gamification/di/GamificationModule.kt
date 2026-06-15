package com.ethicalhacking.core.gamification.di

import android.content.Context
import com.ethicalhacking.core.gamification.engine.XpEngine
import com.ethicalhacking.core.gamification.repository.DailyGoalRepository
import com.ethicalhacking.core.gamification.repository.GamificationRepository
import com.ethicalhacking.core.gamification.repository.HeartsRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object GamificationModule {

    @Provides @Singleton
    fun provideGamificationRepository(@ApplicationContext ctx: Context) =
        GamificationRepository(ctx)

    @Provides @Singleton
    fun provideHeartsRepository(@ApplicationContext ctx: Context) =
        HeartsRepository(ctx)

    @Provides @Singleton
    fun provideDailyGoalRepository(@ApplicationContext ctx: Context) =
        DailyGoalRepository(ctx)

    @Provides @Singleton
    fun provideXpEngine(repo: GamificationRepository) =
        XpEngine(repo)
}
