package com.ethicalhacking.feature.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ethicalhacking.core.common.models.CourseData
import com.ethicalhacking.core.common.repository.CourseLoader
import com.ethicalhacking.core.common.repository.ProgressRepository
import com.ethicalhacking.core.datastore.UserPreferencesRepository
import com.ethicalhacking.core.gamification.model.LevelSystem
import com.ethicalhacking.core.gamification.repository.GamificationRepository
import com.ethicalhacking.core.navigation.CourseEntry
import com.ethicalhacking.core.registry.CourseRegistry
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class HomeHeaderState(
    val totalXp: Int = 0,
    val levelTitle: String = "Script Kiddie",
    val level: Int = 1,
    val streakDays: Int = 0,
)

data class HomePathState(
    val courseId: String,
    val courseData: CourseData,
    val completedLessons: Set<String>,
    val accentColor: Long,
) {
    val currentLessonId: String? = courseData.topics
        .flatMap { it.lessons }
        .firstOrNull { it.id !in completedLessons }
        ?.id
}

class HomeViewModel(app: Application) : AndroidViewModel(app) {

    private val progressRepo = ProgressRepository(app)
    private val gamifyRepo = GamificationRepository(app)
    private val userPrefsRepo = UserPreferencesRepository(app)
    private val courseCache = HashMap<String, CourseData>()

    val headerState: StateFlow<HomeHeaderState> = combine(
        gamifyRepo.totalXp,
        gamifyRepo.streakDays,
    ) { xp, streak ->
        val lvl = LevelSystem.forXp(xp)
        HomeHeaderState(totalXp = xp, levelTitle = lvl.title, level = lvl.level, streakDays = streak)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeHeaderState())

    val activeCourse: StateFlow<CourseEntry?> = userPrefsRepo.preferences
        .map { CourseRegistry.findById(it.activeCourseId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CourseRegistry.findById("pentest"))

    val pathState: StateFlow<HomePathState?> = userPrefsRepo.preferences
        .map { it.activeCourseId }
        .distinctUntilChanged()
        .flatMapLatest { courseId ->
            val entry = CourseRegistry.findById(courseId)
                ?: return@flatMapLatest flowOf(null)
            val courseData = try {
                courseCache.getOrPut(courseId) {
                    CourseLoader.load(getApplication(), "${courseId}_course.json")
                }
            } catch (e: Exception) {
                return@flatMapLatest flowOf(null)
            }
            progressRepo.completedLessons(courseId).map { completed ->
                HomePathState(
                    courseId = courseId,
                    courseData = courseData,
                    completedLessons = completed,
                    accentColor = entry.color,
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun setActiveCourse(id: String) {
        viewModelScope.launch { userPrefsRepo.setActiveCourse(id) }
    }
}
