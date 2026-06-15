package com.ethicalhacking.feature.missions

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ethicalhacking.core.ui.semantics.stableId

@Composable
fun MissionsScreen(
    onBack: () -> Unit,
    onMissionStart: (Mission) -> Unit,
    modifier: Modifier = Modifier,
    vm: MissionsViewModel = viewModel(),
) {
    val state by vm.state.collectAsState()
    MissionsScreenContent(state, onBack, onMissionStart, modifier)
}

/** Stateless Missions UI — tagged "SCREEN.MISSIONS" for real capture. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MissionsScreenContent(
    state: MissionsState,
    onBack: () -> Unit,
    onMissionStart: (Mission) -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.stableId("SCREEN.MISSIONS"),
        topBar = {
            TopAppBar(
                title = { Text("Missions", fontWeight = FontWeight.Bold, color = Color(0xFFFF6B6B)) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color(0xFFFF6B6B)) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A0E1A)),
            )
        },
        containerColor = Color(0xFF0A0E1A),
    ) { padding ->
        // TODO: mission cards — locked (XP gate), in-progress, completed
        Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
            Text("Missions Screen — TODO", color = Color(0xFF8892B0))
        }
    }
}
