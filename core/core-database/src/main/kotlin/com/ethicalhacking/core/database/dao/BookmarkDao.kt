package com.ethicalhacking.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ethicalhacking.core.database.entity.BookmarkEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BookmarkDao {
    @Query("SELECT * FROM bookmarks ORDER BY savedAt DESC")
    fun getAllBookmarks(): Flow<List<BookmarkEntity>>

    @Query("SELECT EXISTS(SELECT 1 FROM bookmarks WHERE courseId = :courseId AND lessonId = :lessonId)")
    fun isBookmarked(courseId: String, lessonId: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun bookmark(b: BookmarkEntity)

    @Query("DELETE FROM bookmarks WHERE courseId = :courseId AND lessonId = :lessonId")
    suspend fun removeBookmark(courseId: String, lessonId: String)
}
