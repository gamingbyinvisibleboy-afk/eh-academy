package com.ethicalhacking.feature.search

import android.content.Context
import com.ethicalhacking.core.common.models.CourseData
import com.google.gson.Gson

object SearchIndex {
    private val gson = Gson()
    private var index: List<SearchResult> = emptyList()
    private var loaded = false

    private val courseAssets = mapOf(
        "pentest"   to "pentest_course.json",
        "recon"     to "recon_course.json",
        "network"   to "network_course.json",
        "webapp"    to "webapp_course.json",
        "wireless"  to "wireless_course.json",
        "redteam"   to "redteam_course.json",
        "forensics" to "forensics_course.json",
        "malware"   to "malware_course.json",
        "crypto"    to "crypto_course.json",
        "social"    to "social_course.json",
    )

    fun load(context: Context) {
        if (loaded) return
        val results = mutableListOf<SearchResult>()
        courseAssets.forEach { (courseId, assetFile) ->
            try {
                val json = context.assets.open(assetFile).bufferedReader().use { it.readText() }
                val course = gson.fromJson(json, CourseData::class.java)
                course.topics.forEach { topic ->
                    topic.lessons.forEach { lesson ->
                        results.add(
                            SearchResult(
                                courseId = courseId,
                                courseTitle = course.title,
                                topicId = topic.id,
                                topicTitle = topic.title,
                                lessonId = lesson.id,
                                lessonTitle = lesson.title,
                                lessonType = lesson.type,
                                tags = lesson.tags,
                            )
                        )
                    }
                }
            } catch (_: Exception) {}
        }
        index = results
        loaded = true
    }

    fun search(query: String): List<SearchResult> {
        if (query.length < 2) return emptyList()
        val q = query.lowercase()
        return index.filter { r ->
            r.lessonTitle.contains(q, ignoreCase = true) ||
            r.topicTitle.contains(q, ignoreCase = true) ||
            r.courseTitle.contains(q, ignoreCase = true) ||
            r.tags.any { it.contains(q, ignoreCase = true) }
        }.take(50)
    }
}
