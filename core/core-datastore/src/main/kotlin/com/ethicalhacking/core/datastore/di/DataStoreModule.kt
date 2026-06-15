package com.ethicalhacking.core.datastore.di

import android.content.Context
import com.ethicalhacking.core.datastore.UserPreferencesRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DataStoreModule {

    @Provides @Singleton
    fun provideUserPreferencesRepository(@ApplicationContext ctx: Context) =
        UserPreferencesRepository(ctx)
}
