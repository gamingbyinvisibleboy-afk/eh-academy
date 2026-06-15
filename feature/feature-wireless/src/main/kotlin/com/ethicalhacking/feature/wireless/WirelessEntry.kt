package com.ethicalhacking.feature.wireless

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.ethicalhacking.core.navigation.CourseEntry

class WirelessEntry : CourseEntry {
    override val id = "wireless"
    override val title = "Wireless Security"
    override val subtitle = "WiFi, Bluetooth & RF hacking"
    override val icon = "📡"
    override val route = "course/wireless"
    override val color = 0xFFBD93F9L

    override fun registerRoutes(builder: NavGraphBuilder, nav: NavController) {
        builder.composable(route) {
            WirelessScreen(onBack = { nav.popBackStack() })
        }
    }
}
