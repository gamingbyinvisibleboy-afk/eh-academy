package com.ethicalhacking.feature.challenges

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
fun ChallengesScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    vm: ChallengesViewModel = viewModel(),
) {
    val state by vm.state.collectAsState()
    ChallengesScreenContent(state = state, onBack = onBack, modifier = modifier)
}

/**
 * Stateless content (Playbook C) so portal capture can render the real screen.
 * Tagged "SCREEN.CHALLENGES".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChallengesScreenContent(
    state: ChallengesState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.stableId("SCREEN.CHALLENGES"),
        topBar = {
            TopAppBar(
                title = { Text("Challenges", fontWeight = FontWeight.Bold, color = Color(0xFFFF6B6B)) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color(0xFFFF6B6B)) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A0E1A)),
            )
        },
        containerColor = Color(0xFF0A0E1A),
    ) { padding ->
        LazyColumn(Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp)) {
            if (state.daily.isNotEmpty()) {
                item { SectionHeader("Daily", resetLabel = "Resets at midnight") }
                items(state.daily) { ChallengeCard(it) }
                item { Spacer(Modifier.height(16.dp)) }
            }
            if (state.weekly.isNotEmpty()) {
                item { SectionHeader("Weekly", resetLabel = "Resets Monday") }
                items(state.weekly) { ChallengeCard(it) }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, resetLabel: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Spacer(Modifier.weight(1f))
        Text(resetLabel, color = Color(0xFF8892B0), fontSize = 11.sp)
    }
}

@Composable
private fun ChallengeCard(c: Challenge) {
    val borderColor = if (c.isComplete) Color(0xFF00FF88).copy(alpha = 0.5f) else Color(0xFF233554)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .background(Color(0xFF111827), RoundedCornerShape(12.dp))
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(c.icon, fontSize = 22.sp, modifier = Modifier.padding(end = 10.dp))
            Column(Modifier.weight(1f)) {
                Text(c.title, color = if (c.isComplete) Color(0xFF00FF88) else Color.White,
                    fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text(c.description, color = Color(0xFF8892B0), fontSize = 11.sp)
            }
            Text("+${c.xpReward} XP", color = Color(0xFF00FF88), fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            LinearProgressIndicator(
                progress = { c.progress },
                modifier = Modifier.weight(1f).height(6.dp),
                color = if (c.isComplete) Color(0xFF00FF88) else Color(0xFF00B4D8),
                trackColor = Color(0xFF1A2233),
            )
            Text("${c.currentCount}/${c.targetCount}", color = Color(0xFF8892B0),
                fontSize = 11.sp, modifier = Modifier.padding(start = 8.dp))
        }
    }
}
