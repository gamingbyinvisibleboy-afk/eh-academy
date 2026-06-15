package com.ethicalhacking.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.ethicalhacking.core.database.entity.StudySessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StudySessionDao {
    @Query("SELECT * FROM study_sessions ORDER BY timestamp DESC LIMIT 100")
    fun getRecentSessions(): Flow<List<StudySessionEntity>>

    @Query("SELECT SUM(durationSeconds) FROM study_sessions WHERE date = :date")
    fun totalSecondsOnDate(date: String): Flow<Long?>

    @Query("SELECT DISTINCT date FROM study_sessions ORDER BY date DESC LIMIT 365")
    fun allStudyDates(): Flow<List<String>>

    @Insert
    suspend fun insert(session: StudySessionEntity)
}
