package com.ethicalhacking.feature.debuglab

import com.ethicalhacking.core.ui.components.DialogCard
import com.ethicalhacking.core.ui.components.HexLessonItem
import com.ethicalhacking.core.ui.components.HexModuleItem
import com.ethicalhacking.core.ui.components.hexLessonPath
import com.ethicalhacking.core.ui.semantics.opensId
import com.ethicalhacking.core.ui.semantics.stableId
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel


@Composable
fun DebugLabScreen(
    onBack: () -> Unit,
    onLessonClick: (lessonId: String) -> Unit,
    onDeveloperToolsClick: () -> Unit = {},
    vm: DebugLabViewModel = viewModel(),
) {
    val state by vm.state.collectAsState()
    DebugLabScreenContent(state, onBack, onLessonClick, onDeveloperToolsClick, vm::resetCourse)
}

/**
 * The reset-progress dialog's card, extracted so portal capture can render it
 * outside the dialog window (PROJECT_MEMORY §8 recipe). Tagged
 * "DEBUG_LAB.DIALOG.RESET_PROGRESS" — opens when tapping the reset icon.
 */
@Composable
fun ResetProgressDialogContent(
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    DialogCard(
        modifier = modifier.stableId("DEBUG_LAB.DIALOG.RESET_PROGRESS"),
        title = { Text("Reset Progress", fontWeight = FontWeight.Bold, color = Color.White) },
        text = { Text("Clear all lesson completions for this debug course?", color = Color(0xFF8892B0)) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF4444)),
            ) { Text("Reset") }
        },
        dismissButton = {
            TextButton(onClick = onCancel) { Text("Cancel", color = Color(0xFF00FF88)) }
        },
    )
}

/** Stateless Debug Lab UI — tagged "SCREEN.DEBUG_LAB" for real capture. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebugLabScreenContent(
    state: DebugLabState,
    onBack: () -> Unit,
    onLessonClick: (lessonId: String) -> Unit,
    onDeveloperToolsClick: () -> Unit,
    onReset: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = Color(0xFF00FF88)
    var showResetDialog by remember { mutableStateOf(false) }

    // Compute which lesson is "current" (first incomplete)
    val completedIds = state.completedLessons
    val currentLessonId = DEBUG_LESSONS.firstOrNull { it.id !in completedIds }?.id

    if (showResetDialog) {
        BasicAlertDialog(onDismissRequest = { showResetDialog = false }) {
            ResetProgressDialogContent(
                onConfirm = { onReset(); showResetDialog = false },
                onCancel = { showResetDialog = false },
            )
        }
    }

    Scaffold(
        modifier = modifier.stableId("SCREEN.DEBUG_LAB"),
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            "Terminal Debug Lab",
                            color = accent,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                        )
                        Text(
                            "${state.completedCount}/${state.totalLessons} lessons complete",
                            color = Color(0xFF8892B0),
                            fontSize = 11.sp,
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, null, tint = accent)
                    }
                },
                actions = {
                    IconButton(
                        onClick = { showResetDialog = true },
                        modifier = Modifier.opensId("DEBUG_LAB.DIALOG.RESET_PROGRESS"),
                    ) {
                        Icon(Icons.Default.Refresh, null, tint = Color(0xFF8892B0))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A0E1A)),
            )
        },
        containerColor = Color(0xFF0A0E1A),
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 48.dp),
        ) {

            // Overall progress bar
            item(key = "progress_bar") {
                Spacer(Modifier.height(8.dp))
                CourseProgressHeader(
                    progress = state.progress,
                    done = state.completedCount,
                    total = state.totalLessons,
                    accent = accent,
                )
            }

            // ── Developer Tools entry ─────────────────────────────────────────
            item(key = "developer_tools") {
                DeveloperToolsBanner(onClick = onDeveloperToolsClick)
            }

            // ── New engine lessons section ────────────────────────────────────
            item(key = "new_engine_banner") {
                EngineSectionBanner(count = NEW_LESSONS.size)
            }
            NEW_LESSONS.forEachIndexed { index, lesson ->
                item(key = "new_lesson_${lesson.id}") {
                    EngineLessonRow(
                        index     = index + 1,
                        title     = lesson.title,
                        minutes   = lesson.estimatedMinutes,
                        tags      = lesson.tags,
                        isComplete = lesson.id in completedIds,
                        onClick   = { onLessonClick(lesson.id) },
                    )
                }
            }

            // Lesson path — the SHARED hexagon snake used by every course.
            hexLessonPath(
                modules = DEBUG_MODULES.map { module ->
                    HexModuleItem(
                        id = module.id,
                        title = module.title,
                        lessons = module.lessons.map { l ->
                            HexLessonItem(
                                id = l.id,
                                title = l.title,
                                type = "lab",
                                durationMin = l.commands.size * 3 + 4,
                            )
                        },
                    )
                },
                completedLessons = completedIds,
                currentLessonId = currentLessonId,
                accent = accent,
                onLessonClick = onLessonClick,
            )
        }
    }
}

// ── Progress header ────────────────────────────────────────────────────────

@Composable
private fun CourseProgressHeader(progress: Float, done: Int, total: Int, accent: Color) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .background(Color(0xFF111827), RoundedCornerShape(14.dp))
            .border(1.dp, accent.copy(0.2f), RoundedCornerShape(14.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "🔧  Terminal Debug & Validation Lab",
                color = accent,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
            )
            Text("${(progress * 100).toInt()}%", color = accent, fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(androidx.compose.foundation.shape.RoundedCornerShape(3.dp)),
            color = accent,
            trackColor = Color(0xFF1E2A3A),
        )
        Text(
            "$done / $total lessons · ${DEBUG_MODULES.size} modules",
            color = Color(0xFF8892B0),
            fontSize = 11.sp,
        )
    }
}

// ── New engine section banner ──────────────────────────────────────────────

@Composable
private fun EngineSectionBanner(count: Int) {
    val accent = Color(0xFF00FF88)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(top = 24.dp, bottom = 6.dp)
            .background(accent.copy(alpha = 0.10f), RoundedCornerShape(16.dp))
            .border(1.dp, accent.copy(alpha = 0.32f), RoundedCornerShape(16.dp))
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("⚡", fontSize = 20.sp)
            Column {
                Text("Engine Preview", color = accent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Text("New block-based lesson format", color = Color(0xFF8892B0), fontSize = 11.sp)
            }
        }
        Text("$count", color = accent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

// ── Engine lesson row (card) ───────────────────────────────────────────────

@Composable
private fun EngineLessonRow(
    index: Int,
    title: String,
    minutes: Int,
    tags: List<String>,
    isComplete: Boolean,
    onClick: () -> Unit,
) {
    val accent = Color(0xFF00FF88)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .background(Color(0xFF111827), RoundedCornerShape(12.dp))
            .border(
                1.dp,
                if (isComplete) accent.copy(0.4f) else Color(0xFF1E2A3A),
                RoundedCornerShape(12.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Number badge
        Box(
            modifier = Modifier
                .size(36.dp)
                .background(
                    if (isComplete) accent.copy(0.15f) else Color(0xFF1E2A3A),
                    RoundedCornerShape(8.dp),
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                if (isComplete) "★" else "$index",
                color = if (isComplete) accent else Color(0xFF8892B0),
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
            )
        }
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(title, color = Color(0xFFE2E8F0), fontWeight = FontWeight.Medium, fontSize = 14.sp)
            Text(
                buildString {
                    append("${minutes}m")
                    if (tags.isNotEmpty()) append(" · ${tags.first()}")
                },
                color = Color(0xFF8892B0),
                fontSize = 11.sp,
            )
        }
        Text(
            if (isComplete) "Done" else "▶",
            color = if (isComplete) accent else Color(0xFF4A5568),
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}

private fun Modifier.clip(shape: androidx.compose.ui.graphics.Shape) =
    this.then(Modifier.background(Color.Transparent, shape))

// ── Developer Tools banner ────────────────────────────────────────────────────

@Composable
private fun DeveloperToolsBanner(onClick: () -> Unit) {
    val accent = Color(0xFF00BFFF)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .padding(top = 8.dp, bottom = 4.dp)
            .background(accent.copy(0.08f), RoundedCornerShape(14.dp))
            .border(1.dp, accent.copy(0.3f), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .background(accent.copy(0.12f), RoundedCornerShape(10.dp))
                .border(1.dp, accent.copy(0.3f), RoundedCornerShape(10.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text("🛠", fontSize = 20.sp)
        }
        Column(Modifier.weight(1f)) {
            Text("Developer Tools", color = accent, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("Platform Inspector · Registry · Stable IDs", color = accent.copy(0.6f), fontSize = 11.sp)
        }
        Text("›", color = accent, fontSize = 20.sp, fontWeight = FontWeight.Bold)
    }
}
