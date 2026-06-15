package com.ethicalhacking.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.ethicalhacking.core.database.entity.MissionProgressEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MissionProgressDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(progress: MissionProgressEntity)

    @Query("SELECT * FROM mission_progress WHERE missionId = :missionId")
    suspend fun getProgress(missionId: String): MissionProgressEntity?

    @Query("SELECT * FROM mission_progress WHERE completed = 1")
    fun completedMissions(): Flow<List<MissionProgressEntity>>

    @Query("SELECT COUNT(*) FROM mission_progress WHERE completed = 1")
    fun completedCount(): Flow<Int>
}
