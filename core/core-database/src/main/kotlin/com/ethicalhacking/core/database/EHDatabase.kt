package com.ethicalhacking.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.ethicalhacking.core.database.dao.BookmarkDao
import com.ethicalhacking.core.database.dao.DrillResultDao
import com.ethicalhacking.core.database.dao.MissionProgressDao
import com.ethicalhacking.core.database.dao.NoteDao
import com.ethicalhacking.core.database.dao.QuizResultDao
import com.ethicalhacking.core.database.dao.StudySessionDao
import com.ethicalhacking.core.database.entity.BookmarkEntity
import com.ethicalhacking.core.database.entity.DrillResultEntity
import com.ethicalhacking.core.database.entity.MissionProgressEntity
import com.ethicalhacking.core.database.entity.NoteEntity
import com.ethicalhacking.core.database.entity.QuizResultEntity
import com.ethicalhacking.core.database.entity.StudySessionEntity

@Database(
    entities = [
        NoteEntity::class,
        BookmarkEntity::class,
        QuizResultEntity::class,
        StudySessionEntity::class,
        DrillResultEntity::class,
        MissionProgressEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class EHDatabase : RoomDatabase() {
    abstract fun noteDao(): NoteDao
    abstract fun bookmarkDao(): BookmarkDao
    abstract fun quizResultDao(): QuizResultDao
    abstract fun studySessionDao(): StudySessionDao
    abstract fun drillResultDao(): DrillResultDao
    abstract fun missionProgressDao(): MissionProgressDao

    companion object {
        @Volatile private var INSTANCE: EHDatabase? = null

        fun getInstance(context: Context): EHDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    EHDatabase::class.java,
                    "eh_academy.db",
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
