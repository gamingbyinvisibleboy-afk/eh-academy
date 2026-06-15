package com.ethicalhacking.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "drill_results")
data class DrillResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val courseId: String,
    val drillId: String,
    val userInput: String,
    val correct: Boolean,
    val xpEarned: Int,
    val attemptedAt: Long = System.currentTimeMillis(),
)
