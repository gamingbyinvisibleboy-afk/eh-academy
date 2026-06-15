package com.ethicalhacking.feature.stats

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ethicalhacking.core.ui.semantics.stableId

@Composable
fun StatsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    vm: StatsViewModel = viewModel(),
) {
    val state by vm.state.collectAsState()
    StatsScreenContent(state = state, onBack = onBack, modifier = modifier)
}

/**
 * Stateless content (Playbook C) so portal capture can render the real screen.
 * Tagged "SCREEN.STATS".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreenContent(
    state: StatsState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.stableId("SCREEN.STATS"),
        topBar = {
            TopAppBar(
                title = { Text("Stats", fontWeight = FontWeight.Bold, color = Color(0xFF4EC9B0)) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color(0xFF4EC9B0)) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A0E1A)),
            )
        },
        containerColor = Color(0xFF0A0E1A),
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp)) {

            // Summary cards row
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard("🔥", "Streak", "${state.streakDays}d", Modifier.weight(1f))
                    StatCard("⚡", "Total XP", "${state.totalXp}", Modifier.weight(1f))
                    StatCard("📚", "Lessons", "${state.totalLessons}", Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatCard("⏱️", "Hours", "${state.totalMinutes / 60}h", Modifier.weight(1f))
                    StatCard("🎯", "Quizzes", "${state.totalQuizzes}", Modifier.weight(1f))
                    StatCard("📈", "Avg Score", "${(state.averageQuizScore * 100).toInt()}%", Modifier.weight(1f))
                }
                Spacer(Modifier.height(20.dp))
            }

            // Activity heatmap
            item {
                Text("Activity", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Spacer(Modifier.height(8.dp))
                // TODO: 52-column grid of day squares, colour by activity level
                Box(
                    Modifier.fillMaxWidth().height(80.dp)
                        .background(Color(0xFF111827), RoundedCornerShape(10.dp)),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("Activity heatmap — TODO", color = Color(0xFF8892B0), fontSize = 12.sp)
                }
                Spacer(Modifier.height(20.dp))
            }

            // Per-course accuracy
            if (state.courseAccuracy.isNotEmpty()) {
                item {
                    Text("Quiz Accuracy per Course", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(Modifier.height(8.dp))
                }
                items(state.courseAccuracy) { c ->
                    Row(
                        Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(c.courseTitle, color = Color.White, fontSize = 13.sp, modifier = Modifier.width(140.dp))
                        LinearProgressIndicator(
                            progress = { c.accuracy },
                            modifier = Modifier.weight(1f).height(8.dp),
                            color = Color(0xFF00FF88),
                            trackColor = Color(0xFF1A2233),
                        )
                        Text("${(c.accuracy * 100).toInt()}%", color = Color(0xFF8892B0), fontSize = 12.sp,
                            modifier = Modifier.width(40.dp).padding(start = 8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCard(emoji: String, label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(Color(0xFF111827), RoundedCornerShape(10.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(emoji, fontSize = 20.sp)
        Text(value, color = Color.White, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
        Text(label, color = Color(0xFF8892B0), fontSize = 10.sp)
    }
}
