package com.ethicalhacking.feature.redteam

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.ethicalhacking.core.navigation.CourseEntry

class RedteamEntry : CourseEntry {
    override val id = "redteam"
    override val title = "Red Teaming"
    override val subtitle = "Advanced adversary simulation"
    override val icon = "🔴"
    override val route = "course/redteam"
    override val color = 0xFFFF4D4DL

    override fun registerRoutes(builder: NavGraphBuilder, nav: NavController) {
        builder.composable(route) {
            RedteamScreen(onBack = { nav.popBackStack() })
        }
    }
}
