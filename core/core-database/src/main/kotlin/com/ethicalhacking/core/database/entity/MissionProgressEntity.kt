package com.ethicalhacking.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "mission_progress")
data class MissionProgressEntity(
    @PrimaryKey val missionId: String,
    val currentStep: Int,
    val completed: Boolean,
    val xpEarned: Int,
    val startedAt: Long,
    val completedAt: Long? = null,
)
