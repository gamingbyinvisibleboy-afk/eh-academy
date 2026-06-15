package com.ethicalhacking.feature.network

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.ethicalhacking.core.navigation.CourseEntry

class NetworkEntry : CourseEntry {
    override val id = "network"
    override val title = "Network Security"
    override val subtitle = "Protocols, sniffing & exploitation"
    override val icon = "🌐"
    override val route = "course/network"
    override val color = 0xFF4D79FFL

    override fun registerRoutes(builder: NavGraphBuilder, nav: NavController) {
        builder.composable(route) {
            NetworkScreen(
                onBack = { nav.popBackStack() },
                onOpenLesson = { lessonId -> nav.navigate("lesson/$id/$lessonId") },
            )
        }
    }
}
