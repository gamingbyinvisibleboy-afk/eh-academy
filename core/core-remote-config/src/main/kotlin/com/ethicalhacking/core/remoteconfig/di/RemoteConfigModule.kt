package com.ethicalhacking.core.remoteconfig.di

import android.content.Context
import com.ethicalhacking.core.remoteconfig.RemoteConfigRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RemoteConfigModule {

    @Provides @Singleton
    fun provideRemoteConfigRepository(
        @ApplicationContext ctx: Context,
        @RemoteConfigUrl url: String,
    ) = RemoteConfigRepository(ctx, url)
}

@javax.inject.Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class RemoteConfigUrl
