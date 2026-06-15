package com.ethicalhacking.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.ethicalhacking.core.database.entity.QuizResultEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface QuizResultDao {
    @Query("SELECT * FROM quiz_results WHERE courseId = :courseId ORDER BY completedAt DESC")
    fun getResultsForCourse(courseId: String): Flow<List<QuizResultEntity>>

    @Query("SELECT SUM(xpEarned) FROM quiz_results")
    fun totalXpFromQuizzes(): Flow<Int?>

    @Insert
    suspend fun insert(result: QuizResultEntity)
}
