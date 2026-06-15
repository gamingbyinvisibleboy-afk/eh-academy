package com.ethicalhacking.feature.bookmarks

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ethicalhacking.core.database.EHDatabase
import com.ethicalhacking.core.database.entity.BookmarkEntity
import com.ethicalhacking.core.gamification.engine.XpEngine
import com.ethicalhacking.core.gamification.repository.GamificationRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class BookmarksViewModel(app: Application) : AndroidViewModel(app) {
    private val db = EHDatabase.getInstance(app)
    private val xpEngine = XpEngine(GamificationRepository(app))

    val bookmarks: StateFlow<List<BookmarkEntity>> =
        db.bookmarkDao().getAllBookmarks()
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun isBookmarked(courseId: String, lessonId: String): Flow<Boolean> =
        db.bookmarkDao().isBookmarked(courseId, lessonId)

    fun toggleBookmark(courseId: String, lessonId: String, lessonTitle: String, courseTitle: String) =
        viewModelScope.launch {
            val isMarked = db.bookmarkDao().isBookmarked(courseId, lessonId).first()
            if (isMarked) {
                db.bookmarkDao().removeBookmark(courseId, lessonId)
            } else {
                db.bookmarkDao().bookmark(BookmarkEntity(courseId = courseId, lessonId = lessonId, lessonTitle = lessonTitle, courseTitle = courseTitle))
                xpEngine.onBookmarkAdded()
            }
        }

    fun removeBookmark(bookmark: BookmarkEntity) = viewModelScope.launch { db.bookmarkDao().removeBookmark(bookmark.courseId, bookmark.lessonId) }
}
