package com.ethicalhacking.feature.debuglab

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ethicalhacking.core.common.repository.ProgressRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class DebugLabState(
    val completedLessons: Set<String> = emptySet(),
) {
    val totalLessons: Int get() = DEBUG_MODULES.sumOf { it.lessons.size } + NEW_LESSONS.size
    val completedCount: Int get() = completedLessons.size
    val progress: Float get() = if (totalLessons == 0) 0f else completedCount.toFloat() / totalLessons

    fun isLessonDone(lessonId: String) = lessonId in completedLessons
    fun isModuleDone(moduleId: String): Boolean {
        val m = DEBUG_MODULES.find { it.id == moduleId } ?: return false
        return m.lessons.all { it.id in completedLessons }
    }
}

class DebugLabViewModel(app: Application) : AndroidViewModel(app) {
    private val progressRepo = ProgressRepository(app)

    private val _completed = MutableStateFlow<Set<String>>(emptySet())

    val state: StateFlow<DebugLabState> = _completed
        .map { DebugLabState(completedLessons = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DebugLabState())

    init {
        progressRepo.completedLessons(DEBUG_COURSE_ID)
            .onEach { _completed.value = it }
            .launchIn(viewModelScope)
    }

    fun resetCourse() {
        viewModelScope.launch {
            progressRepo.resetCourse(DEBUG_COURSE_ID)
        }
    }
}
