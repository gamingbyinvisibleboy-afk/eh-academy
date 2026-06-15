package com.ethicalhacking.core.database.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "bookmarks", indices = [Index(value = ["courseId", "lessonId"], unique = true)])
data class BookmarkEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val courseId: String,
    val lessonId: String,
    val lessonTitle: String,
    val courseTitle: String,
    val savedAt: Long = System.currentTimeMillis(),
)
