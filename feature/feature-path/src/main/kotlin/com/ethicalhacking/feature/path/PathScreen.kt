package com.ethicalhacking.feature.path

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ethicalhacking.core.navigation.CourseEntry
import com.ethicalhacking.core.ui.semantics.stableId

@Composable
fun PathScreen(
    courses: List<CourseEntry>,
    onCourseClick: (CourseEntry) -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
    vm: PathViewModel = viewModel(),
) {
    val state by vm.state.collectAsState()
    PathScreenContent(courses, state, onCourseClick, onProfileClick, modifier)
}

/** Stateless Path UI — tagged "SCREEN.PATH" for real capture. */
@Composable
fun PathScreenContent(
    courses: List<CourseEntry>,
    state: PathState,
    onCourseClick: (CourseEntry) -> Unit,
    onProfileClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .stableId("SCREEN.PATH")
            .fillMaxSize()
            .background(Color(0xFF0A0E1A)),
    ) {
        // TODO: StreakBanner + DailyGoalRing from core-ui
        // TODO: Zigzag PathNode list — unlocked nodes navigable, locked show padlock
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Path Screen — TODO", color = Color(0xFF8892B0))
        }
    }
}
