package com.ethicalhacking.feature.webapp

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.ethicalhacking.core.navigation.CourseEntry

class WebappEntry : CourseEntry {
    override val id = "webapp"
    override val title = "Web App Security"
    override val subtitle = "OWASP Top 10 & beyond"
    override val icon = "🕷"
    override val route = "course/webapp"
    override val color = 0xFFFF9F43L

    override fun registerRoutes(builder: NavGraphBuilder, nav: NavController) {
        builder.composable(route) {
            WebappScreen(onBack = { nav.popBackStack() })
        }
    }
}
