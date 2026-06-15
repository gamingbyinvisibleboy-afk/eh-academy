package com.ethicalhacking.core.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder

interface CourseEntry {
    val id: String
    val title: String
    val subtitle: String
    val icon: String
    val route: String
    val color: Long

    /**
     * Curriculum-level metadata for this course.
     *
     * Override in each [CourseEntry] implementation to provide course description,
     * stages, prerequisites, and tags. The default is an empty [CourseMetadata] so
     * existing implementations compile without modification.
     */
    val metadata: CourseMetadata get() = CourseMetadata()

    fun registerRoutes(builder: NavGraphBuilder, nav: NavController)
}
