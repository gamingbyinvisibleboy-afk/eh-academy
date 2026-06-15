package com.ethicalhacking.feature.social

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.ethicalhacking.core.navigation.CourseEntry

class SocialEntry : CourseEntry {
    override val id = "social"
    override val title = "Social Engineering"
    override val subtitle = "Human hacking techniques"
    override val icon = "🎭"
    override val route = "course/social"
    override val color = 0xFFCCD6F6L

    override fun registerRoutes(builder: NavGraphBuilder, nav: NavController) {
        builder.composable(route) {
            SocialScreen(onBack = { nav.popBackStack() })
        }
    }
}
