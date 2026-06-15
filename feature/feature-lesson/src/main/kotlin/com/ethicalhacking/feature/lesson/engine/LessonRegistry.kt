package com.ethicalhacking.feature.lesson.engine

/**
 * Runtime registry for lesson discovery.
 *
 * Lessons are registered at application startup by each course module.
 * The engine never depends on hardcoded lesson lists — all discovery
 * goes through this registry.
 *
 * Registration pattern (call from Application.onCreate or course init):
 *
 *   LessonRegistry.register(*TERMUX_EXPLORER_LESSONS.toTypedArray())
 *
 * Query examples:
 *
 *   LessonRegistry.findById("eng_pwd")
 *   LessonRegistry.findByCourse("termux-explorer")
 *   LessonRegistry.isUnlocked("eng_ls", completedIds)
 */
object LessonRegistry {
    private val _lessons = mutableMapOf<String, Lesson>()

    val all: List<Lesson> get() = _lessons.values.toList()

    fun register(vararg lessons: Lesson) {
        lessons.forEach { lesson ->
            _lessons[lesson.id] = lesson
            BlockRegistry.registerFromLesson(lesson)
        }
    }

    fun register(lessons: Collection<Lesson>) {
        lessons.forEach { lesson ->
            _lessons[lesson.id] = lesson
            BlockRegistry.registerFromLesson(lesson)
        }
    }

    fun findById(id: String): Lesson? = _lessons[id]

    fun findByCourse(courseId: String): List<Lesson> =
        _lessons.values.filter { it.metadata.courseId == courseId }

    fun findByStage(stage: String): List<Lesson> =
        _lessons.values.filter { it.metadata.stage == stage }

    fun findByDifficulty(difficulty: Difficulty): List<Lesson> =
        _lessons.values.filter { it.metadata.difficulty == difficulty }

    fun findByTag(tag: String): List<Lesson> =
        _lessons.values.filter { tag in it.tags }

    fun findPrerequisites(lessonId: String): List<Lesson> {
        val lesson = findById(lessonId) ?: return emptyList()
        return lesson.metadata.prerequisites.mapNotNull { findById(it) }
    }

    /**
     * Returns true if every prerequisite for [lessonId] is in [completedIds].
     * A lesson with no prerequisites is always unlocked.
     */
    fun isUnlocked(lessonId: String, completedIds: Set<String>): Boolean {
        val lesson = findById(lessonId) ?: return false
        return lesson.metadata.prerequisites.all { it in completedIds }
    }

    /** Removes all registrations. Intended for use in tests only. */
    fun clear() = _lessons.clear()
}
