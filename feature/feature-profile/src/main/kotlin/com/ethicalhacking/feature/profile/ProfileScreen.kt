package com.ethicalhacking.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ethicalhacking.core.ui.components.EHProgressBar
import com.ethicalhacking.core.ui.semantics.stableId

@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    vm: ProfileViewModel = viewModel(),
) {
    val state by vm.state.collectAsState()
    ProfileScreenContent(state, onBack, modifier)
}

/** Stateless Profile UI — tagged "SCREEN.PROFILE" for real capture. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreenContent(
    state: ProfileState,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = Color(0xFF00FF88)

    Scaffold(
        modifier = modifier.stableId("SCREEN.PROFILE"),
        topBar = {
            TopAppBar(
                title = { Text("Profile", fontWeight = FontWeight.Bold, color = accent) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = accent) } },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A0E1A)),
            )
        },
        containerColor = Color(0xFF0A0E1A),
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(vertical = 16.dp),
        ) {
            item {
                // Avatar + name + level
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Box(
                        modifier = Modifier.size(96.dp).clip(CircleShape)
                            .background(Color(0xFF1C2537))
                            .border(2.dp, accent, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("👤", fontSize = 48.sp)
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(state.userName, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    Text("${state.level.title}  ·  Level ${state.level.level}", color = accent, style = MaterialTheme.typography.bodyMedium)
                }
            }
            item {
                // XP card
                Column(
                    Modifier.fillMaxWidth().background(Color(0xFF111827), RoundedCornerShape(16.dp))
                        .border(1.dp, Color(0xFF233554), RoundedCornerShape(16.dp)).padding(16.dp)
                ) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${state.totalXp} XP", fontWeight = FontWeight.Bold, color = Color(0xFFFFD700), fontSize = 20.sp)
                        Text("Next: ${state.level.xpForNext} XP", color = Color(0xFF8892B0), fontSize = 13.sp)
                    }
                    Spacer(Modifier.height(8.dp))
                    EHProgressBar(progress = state.levelProgress, color = Color(0xFFFFD700))
                    Spacer(Modifier.height(4.dp))
                    Text("${((state.levelProgress) * 100).toInt()}% to Level ${state.level.level + 1}", style = MaterialTheme.typography.labelSmall, color = Color(0xFF8892B0))
                }
            }
            item {
                // Streak card
                Row(
                    Modifier.fillMaxWidth().background(Color(0xFF111827), RoundedCornerShape(16.dp))
                        .border(1.dp, Color(0xFF233554), RoundedCornerShape(16.dp)).padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("🔥", fontSize = 40.sp)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text("${state.streakDays}", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF9F43))
                        Text("Day Streak", color = Color(0xFF8892B0))
                    }
                }
            }
            if (state.earnedBadges.isNotEmpty()) {
                item {
                    Text("Badges Earned", fontWeight = FontWeight.Bold, color = Color.White, fontSize = 16.sp)
                    Spacer(Modifier.height(8.dp))
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        modifier = Modifier.height(((state.earnedBadges.size / 4 + 1) * 90).dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        items(state.earnedBadges) { badge ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.background(Color(0xFF1C2537), RoundedCornerShape(12.dp)).padding(8.dp),
                            ) {
                                Text(badge.icon, fontSize = 28.sp)
                                Text(badge.name, fontSize = 9.sp, color = Color(0xFF8892B0), textAlign = TextAlign.Center, maxLines = 2)
                            }
                        }
                    }
                }
            }
        }
    }
}
