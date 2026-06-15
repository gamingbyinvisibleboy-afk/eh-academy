package com.ethicalhacking.feature.achievements

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ethicalhacking.core.ui.semantics.stableId

@Composable
fun AchievementsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    vm: AchievementsViewModel = viewModel(),
) {
    val state by vm.state.collectAsState()
    AchievementsScreenContent(state, onBack, modifier)
}

/** Stateless Achievements UI — tagged "SCREEN.ACHIEVEMENTS" for real capture. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchievementsScreenContent(
    state: AchievementsState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Scaffold(
        modifier = modifier.stableId("SCREEN.ACHIEVEMENTS"),
        topBar = {
            TopAppBar(
                title = { Text("Achievements", fontWeight = FontWeight.Bold, color = Color(0xFFFFD700)) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color(0xFFFFD700)) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A0E1A)),
            )
        },
        containerColor = Color(0xFF0A0E1A),
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            // Stats bar
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${state.totalEarned}", color = Color(0xFFFFD700), fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                    Text("Earned", color = Color(0xFF8892B0), fontSize = 11.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("${state.items.size - state.totalEarned}", color = Color(0xFF8892B0), fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                    Text("Locked", color = Color(0xFF8892B0), fontSize = 11.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("+${state.totalXpFromBadges} XP", color = Color(0xFF00FF88), fontWeight = FontWeight.ExtraBold, fontSize = 22.sp)
                    Text("From badges", color = Color(0xFF8892B0), fontSize = 11.sp)
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                items(state.items) { item ->
                    BadgeCard(item)
                }
            }
        }
    }
}

@Composable
private fun BadgeCard(item: AchievementItem) {
    val borderColor = if (item.earned) Color(0xFFFFD700).copy(alpha = 0.6f) else Color(0xFF233554)
    Column(
        modifier = Modifier
            .alpha(if (item.earned) 1f else 0.4f)
            .background(Color(0xFF111827), RoundedCornerShape(12.dp))
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(item.badge.icon, fontSize = 32.sp)
        Spacer(Modifier.height(6.dp))
        Text(item.badge.name, color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center, maxLines = 2)
        if (item.badge.xpReward > 0) {
            Text("+${item.badge.xpReward} XP", color = Color(0xFF00FF88), fontSize = 9.sp)
        }
    }
}
