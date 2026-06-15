package com.ethicalhacking.feature.crypto

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.compose.composable
import com.ethicalhacking.core.navigation.CourseEntry

class CryptoEntry : CourseEntry {
    override val id = "crypto"
    override val title = "Cryptography"
    override val subtitle = "Breaking & building crypto systems"
    override val icon = "🔐"
    override val route = "course/crypto"
    override val color = 0xFFFFD700L

    override fun registerRoutes(builder: NavGraphBuilder, nav: NavController) {
        builder.composable(route) {
            CryptoScreen(onBack = { nav.popBackStack() })
        }
    }
}
