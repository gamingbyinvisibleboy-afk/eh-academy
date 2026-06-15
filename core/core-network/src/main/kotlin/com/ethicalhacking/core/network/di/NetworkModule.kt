package com.ethicalhacking.core.network.di

import com.ethicalhacking.core.network.ApiService
import com.ethicalhacking.core.network.NetworkClient
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides @Singleton
    fun provideApiService(): ApiService = NetworkClient.create()

    @Provides @Singleton
    fun provideOkHttpClient() = NetworkClient.okHttp
}
