package com.ethicalhacking.app.di

import com.ethicalhacking.app.BuildConfig
import com.ethicalhacking.core.remoteconfig.di.RemoteConfigUrl
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides @RemoteConfigUrl
    fun provideRemoteConfigUrl(): String = BuildConfig.REMOTE_CONFIG_URL
}
