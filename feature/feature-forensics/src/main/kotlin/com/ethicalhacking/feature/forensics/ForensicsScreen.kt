package com.ethicalhacking.feature.forensics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import com.ethicalhacking.core.ui.components.EHProgressBar
import com.ethicalhacking.core.ui.components.HexLessonItem
import com.ethicalhacking.core.ui.components.HexModuleItem
import com.ethicalhacking.core.ui.components.hexLessonPath

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForensicsScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    vm: ForensicsViewModel = viewModel(),
) {
    val state by vm.state.collectAsState()
    val accent = Color(0xFF1DE9B6L)

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = state.course.title,
                        fontWeight = FontWeight.Bold,
                        color = accent,
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = accent)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background,
                ),
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
    ) { padding ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            item {
                Text(
                    text = state.course.description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(bottom = 8.dp),
                )
                EHProgressBar(progress = state.progress, color = accent)
                Text(
                    text = "${state.completedLessons.size}/${state.totalLessons} lessons · ${(state.progress * 100).toInt()}% complete",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
                )
            }
            hexLessonPath(
                modules = state.course.topics.map { topic ->
                    HexModuleItem(
                        id = topic.id,
                        title = topic.title,
                        lessons = topic.lessons.map { l ->
                            HexLessonItem(id = l.id, title = l.title, type = l.type, durationMin = l.durationMin)
                        },
                    )
                },
                completedLessons = state.completedLessons,
                currentLessonId = state.course.topics.flatMap { it.lessons }
                    .firstOrNull { it.id !in state.completedLessons }?.id,
                accent = accent,
                onLessonClick = { vm.toggleLesson(it) },
            )
            item { Spacer(Modifier.height(24.dp)) }
        }
    }
}
