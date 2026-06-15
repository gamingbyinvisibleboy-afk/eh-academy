package com.ethicalhacking.core.registry

import com.ethicalhacking.core.navigation.CourseEntry

object CourseRegistry {
    private val _courses = mutableListOf<CourseEntry>()
    val all: List<CourseEntry> get() = _courses.toList()

    fun register(vararg entries: CourseEntry) { _courses.addAll(entries) }
    fun findById(id: String): CourseEntry? = _courses.firstOrNull { it.id == id }
    fun search(query: String): List<CourseEntry> =
        _courses.filter {
            it.title.contains(query, ignoreCase = true) ||
                it.subtitle.contains(query, ignoreCase = true)
        }

    fun toPlatformEntries(): List<PlatformEntry> = _courses.map { it.toPlatformEntry() }
}

private fun CourseEntry.toPlatformEntry() = PlatformEntry(
    id = "COURSE.${id.uppercase().replace("-", "_")}",
    displayName = title,
    type = EntryType.COURSE,
    description = subtitle,
    metadata = mapOf(
        "courseId" to id,
        "icon" to icon,
        "route" to route,
    ),
)
