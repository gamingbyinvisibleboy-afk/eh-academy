package com.ethicalhacking.feature.network

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ethicalhacking.core.common.models.CourseData
import com.ethicalhacking.core.common.repository.CourseLoader
import com.ethicalhacking.core.common.repository.ProgressRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class NetworkState(
    val course: CourseData,
    val completedLessons: Set<String> = emptySet(),
) {
    val totalLessons: Int get() = course.topics.sumOf { it.lessons.size }
    val progress: Float get() = if (totalLessons == 0) 0f else completedLessons.size.toFloat() / totalLessons
}

class NetworkViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = ProgressRepository(app)
    private val courseData: CourseData = CourseLoader.load(app, "network_course.json")

    private val _completed = MutableStateFlow<Set<String>>(emptySet())

    val state: StateFlow<NetworkState> = _completed
        .map { NetworkState(course = courseData, completedLessons = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), NetworkState(courseData))

    init {
        viewModelScope.launch {
            repo.completedLessons(courseData.id).collect { _completed.value = it }
        }
    }

    fun toggleLesson(lessonId: String) = viewModelScope.launch {
        if (lessonId in _completed.value) {
            repo.markIncomplete(courseData.id, lessonId)
        } else {
            repo.markComplete(courseData.id, lessonId)
        }
    }
}
