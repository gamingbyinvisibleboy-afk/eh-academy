package com.ethicalhacking.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "study_sessions")
data class StudySessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val courseId: String,
    val lessonId: String,
    val durationSeconds: Long,
    val date: String,  // "yyyy-MM-dd"
    val timestamp: Long = System.currentTimeMillis(),
)
