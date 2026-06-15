package com.ethicalhacking.core.analytics.di

import com.ethicalhacking.core.analytics.repository.AnalyticsRepository
import com.ethicalhacking.core.analytics.tracker.AnalyticsTracker
import com.ethicalhacking.core.analytics.tracker.LocalAnalyticsTracker
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class AnalyticsModule {

    @Binds @IntoSet @Singleton
    abstract fun bindLocalTracker(impl: LocalAnalyticsTracker): AnalyticsTracker
}
