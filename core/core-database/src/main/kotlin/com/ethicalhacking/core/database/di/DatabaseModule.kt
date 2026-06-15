package com.ethicalhacking.core.database.di

import android.content.Context
import com.ethicalhacking.core.database.EHDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides @Singleton
    fun provideDatabase(@ApplicationContext ctx: Context): EHDatabase =
        EHDatabase.getInstance(ctx)

    @Provides fun provideNoteDao(db: EHDatabase) = db.noteDao()
    @Provides fun provideBookmarkDao(db: EHDatabase) = db.bookmarkDao()
    @Provides fun provideQuizResultDao(db: EHDatabase) = db.quizResultDao()
    @Provides fun provideStudySessionDao(db: EHDatabase) = db.studySessionDao()
    @Provides fun provideDrillResultDao(db: EHDatabase) = db.drillResultDao()
    @Provides fun provideMissionProgressDao(db: EHDatabase) = db.missionProgressDao()
}
