package com.ethicalhacking.feature.forensics

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.ethicalhacking.core.navigation.CourseEntry

class ForensicsEntry : CourseEntry {
    override val id = "forensics"
    override val title = "Digital Forensics"
    override val subtitle = "Evidence collection & analysis"
    override val icon = "🔬"
    override val route = "course/forensics"
    override val color = 0xFF1DE9B6L

    override fun registerRoutes(builder: NavGraphBuilder, nav: NavController) {
        builder.composable(route) {
            ForensicsScreen(onBack = { nav.popBackStack() })
        }
    }
}
