package com.ethicalhacking.feature.recon

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.ethicalhacking.core.navigation.CourseEntry

class ReconEntry : CourseEntry {
    override val id = "recon"
    override val title = "Reconnaissance & OSINT"
    override val subtitle = "Passive & active intel gathering"
    override val icon = "🔍"
    override val route = "course/recon"
    override val color = 0xFF00B4D8L

    override fun registerRoutes(builder: NavGraphBuilder, nav: NavController) {
        builder.composable(route) {
            ReconScreen(onBack = { nav.popBackStack() })
        }
    }
}
