package com.ethicalhacking.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import dagger.hilt.android.AndroidEntryPoint
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ethicalhacking.app.navigation.AppNavGraph
import com.ethicalhacking.core.ui.theme.EthicalHackingTheme

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            EthicalHackingTheme {
                AppNavGraph()
            }
        }
    }
}
