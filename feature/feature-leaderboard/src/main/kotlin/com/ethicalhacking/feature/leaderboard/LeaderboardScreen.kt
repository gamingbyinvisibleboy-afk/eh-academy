package com.ethicalhacking.feature.leaderboard

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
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
fun LeaderboardScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    vm: LeaderboardViewModel = viewModel(),
) {
    val entries by vm.entries.collectAsState()
    LeaderboardScreenContent(entries = entries, onBack = onBack, modifier = modifier)
}

/**
 * Stateless content (Playbook C) so portal capture can render the real screen.
 * Tagged "SCREEN.LEADERBOARD".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LeaderboardScreenContent(
    entries: List<LeaderboardEntry>,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.stableId("SCREEN.LEADERBOARD"),
        topBar = {
            TopAppBar(
                title = { Text("Leaderboard", fontWeight = FontWeight.Bold, color = Color(0xFFFFD700)) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color(0xFFFFD700)) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A0E1A)),
            )
        },
        containerColor = Color(0xFF0A0E1A),
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
        ) {
            item {
                Text("Top Hackers", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 18.sp,
                    modifier = Modifier.padding(bottom = 8.dp))
            }
            itemsIndexed(entries) { _, entry ->
                val rankColor = when (entry.rank) { 1 -> Color(0xFFFFD700); 2 -> Color(0xFFCCCCCC); 3 -> Color(0xFFCD7F32); else -> Color(0xFF8892B0) }
                val bg = if (entry.isCurrentUser) Color(0xFF1C2537) else Color(0xFF111827)
                val border = if (entry.isCurrentUser) Color(0xFF00FF88) else Color(0xFF233554)
                Row(
                    modifier = Modifier.fillMaxWidth().background(bg, RoundedCornerShape(12.dp))
                        .border(1.dp, border, RoundedCornerShape(12.dp)).padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("#${entry.rank}", fontWeight = FontWeight.Bold, color = rankColor, modifier = Modifier.width(36.dp))
                    Text(entry.badge, fontSize = 22.sp, modifier = Modifier.padding(horizontal = 8.dp))
                    Column(Modifier.weight(1f)) {
                        Text(entry.name, fontWeight = FontWeight.Bold, color = if (entry.isCurrentUser) Color(0xFF00FF88) else Color.White)
                        Text("Level ${entry.level}", style = MaterialTheme.typography.labelSmall, color = Color(0xFF8892B0))
                    }
                    Text("${entry.xp} XP", fontWeight = FontWeight.Bold, color = Color(0xFFFFD700))
                }
            }
        }
    }
}
