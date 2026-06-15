package com.ethicalhacking.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "quiz_results")
data class QuizResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val courseId: String,
    val topicId: String,
    val score: Int,
    val totalQuestions: Int,
    val xpEarned: Int,
    val completedAt: Long = System.currentTimeMillis(),
)
