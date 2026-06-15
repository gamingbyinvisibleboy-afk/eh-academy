package com.ethicalhacking.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.ethicalhacking.core.database.entity.DrillResultEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DrillResultDao {
    @Insert
    suspend fun insert(result: DrillResultEntity)

    @Query("SELECT * FROM drill_results WHERE courseId = :courseId ORDER BY attemptedAt DESC")
    fun getForCourse(courseId: String): Flow<List<DrillResultEntity>>

    @Query("SELECT COUNT(*) FROM drill_results WHERE correct = 1")
    fun totalCorrect(): Flow<Int>

    @Query("SELECT * FROM drill_results WHERE drillId = :drillId ORDER BY attemptedAt DESC LIMIT 5")
    suspend fun getAttemptsForDrill(drillId: String): List<DrillResultEntity>
}
