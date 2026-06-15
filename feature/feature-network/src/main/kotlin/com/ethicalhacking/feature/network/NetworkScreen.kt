package com.ethicalhacking.feature.network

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
import com.ethicalhacking.core.ui.components.LessonStartDialog
import com.ethicalhacking.feature.lesson.engine.LessonRegistry

/** The lesson a tapped node is about to start (drives the Duolingo start dialog). */
private data class PendingLesson(
    val id: String, val title: String, val module: String, val xp: Int,
    val registered: Boolean, val typeLabel: String = "",
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NetworkScreen(
    onBack: () -> Unit,
    onOpenLesson: (String) -> Unit = {},
    modifier: Modifier = Modifier,
    vm: NetworkViewModel = viewModel(),
) {
    val state by vm.state.collectAsState()
    val accent = Color(0xFF4D79FFL)
    var pending by remember { mutableStateOf<PendingLesson?>(null) }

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
                // Tapping any node opens the Duolingo-style start dialog.
                onLessonClick = { id ->
                    val topic = state.course.topics.firstOrNull { t -> t.lessons.any { it.id == id } }
                    val l = topic?.lessons?.firstOrNull { it.id == id }
                    if (topic != null && l != null) {
                        val reg = LessonRegistry.findById(id)
                        pending = PendingLesson(
                            id = id, title = l.title, module = topic.title,
                            xp = reg?.xpReward ?: (20 + l.durationMin * 5),
                            registered = reg != null,
                            typeLabel = when (l.type.lowercase()) {
                                "theory", "concept" -> "📖 Concept"
                                "lab", "practice" -> "⌨️ Practice"
                                "demo" -> "👁 Demo"
                                "quiz" -> "❓ Quiz"
                                "boss", "challenge" -> "🏆 Boss"
                                else -> ""
                            },
                        )
                    }
                },
            )
            item { Spacer(Modifier.height(24.dp)) }
        }
    }

    pending?.let { p ->
        LessonStartDialog(
            moduleName = p.module,
            lessonTitle = p.title,
            xp = p.xp,
            accent = accent,
            locked = !p.registered,
            typeLabel = p.typeLabel,
            onStart = { val id = p.id; pending = null; onOpenLesson(id) },
            onDismiss = { pending = null },
        )
    }
}
