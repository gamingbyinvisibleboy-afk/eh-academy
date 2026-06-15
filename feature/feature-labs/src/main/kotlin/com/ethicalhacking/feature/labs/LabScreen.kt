package com.ethicalhacking.feature.labs

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ethicalhacking.core.lab.LabEnvironment
import com.ethicalhacking.core.lab.LabSession
import com.ethicalhacking.core.lab.LabState
import com.ethicalhacking.feature.terminal.TerminalPanel
import kotlinx.coroutines.flow.collectLatest

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LabScreen(
    environment: LabEnvironment,
    lessonId: String,
    courseId: String,
    onBack: () -> Unit,
    onLabComplete: (passed: Boolean, score: Int, maxScore: Int) -> Unit,
    vm: LabViewModel = hiltViewModel(),
) {
    val labState by vm.labState.collectAsState()
    val session by vm.currentSession.collectAsState()
    val accent = Color(0xFF00FF88)

    LaunchedEffect(Unit) {
        vm.startLab(environment, lessonId, courseId)
    }

    LaunchedEffect(Unit) {
        vm.events.collectLatest { event ->
            when (event) {
                is LabEvent.LabCompleted -> onLabComplete(event.result.passed, event.result.score, event.result.maxScore)
                else -> Unit
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(environment.name, color = accent, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { vm.teardown(); onBack() }) {
                        Icon(Icons.Default.ArrowBack, null, tint = accent)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A0E1A)),
            )
        },
        containerColor = Color(0xFF0A0E1A),
    ) { padding ->
        AnimatedContent(
            targetState = labState,
            label = "lab_state",
            modifier = Modifier.fillMaxSize().padding(padding),
        ) { state ->
            when (state) {
                is LabState.Idle, is LabState.Teardown -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Lab ended.", color = Color(0xFF8892B0))
                    }
                }
                is LabState.Initializing -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            CircularProgressIndicator(color = accent)
                            Spacer(Modifier.height(12.dp))
                            Text("Setting up lab environment…", color = Color(0xFF8892B0))
                        }
                    }
                }
                is LabState.Failed -> {
                    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Lab Setup Failed", color = Color(0xFFFF6B6B), fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Text(state.reason, color = Color(0xFF8892B0), fontSize = 13.sp)
                            Spacer(Modifier.height(16.dp))
                            Button(
                                onClick = { vm.startLab(environment, lessonId, courseId) },
                                colors = ButtonDefaults.buttonColors(containerColor = accent),
                            ) {
                                Text("Retry", color = Color(0xFF0A0E1A))
                            }
                        }
                    }
                }
                is LabState.Ready, is LabState.Running -> {
                    if (session != null) {
                        ActiveLabContent(session!!, accent, onComplete = { vm.completeLab() })
                    }
                }
                is LabState.Completed -> {
                    CompletedLabContent(state, accent, onBack = onBack)
                }
            }
        }
    }
}

@Composable
private fun ActiveLabContent(
    session: LabSession,
    accent: Color,
    onComplete: () -> Unit,
) {
    Column(
        Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        // Steps list
        LazyColumn(
            Modifier.weight(1f).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(vertical = 12.dp),
        ) {
            itemsIndexed(session.steps) { index, step ->
                val isCurrentStep = session.currentStep?.id == step.id
                val isDone = step.completed

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            if (isCurrentStep) Color(0xFF0D2137) else Color(0xFF111827),
                            RoundedCornerShape(10.dp),
                        )
                        .border(
                            1.dp,
                            if (isCurrentStep) accent.copy(0.4f) else Color(0xFF1E2A3A),
                            RoundedCornerShape(10.dp),
                        )
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(
                                when {
                                    isDone -> accent
                                    isCurrentStep -> Color(0xFF233554)
                                    else -> Color(0xFF1E2A3A)
                                },
                                CircleShape,
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (isDone) {
                            Icon(Icons.Default.Check, null, tint = Color(0xFF0A0E1A), modifier = Modifier.size(16.dp))
                        } else if (!isCurrentStep) {
                            Icon(Icons.Default.Lock, null, tint = Color(0xFF4A5568), modifier = Modifier.size(14.dp))
                        } else {
                            Text("${index + 1}", color = accent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }

                    Column(Modifier.weight(1f)) {
                        Text(
                            step.instruction,
                            color = if (isCurrentStep) Color.White else Color(0xFF8892B0),
                            fontSize = 13.sp,
                            fontWeight = if (isCurrentStep) FontWeight.SemiBold else FontWeight.Normal,
                        )
                        if (step.hint.isNotBlank() && isCurrentStep) {
                            Spacer(Modifier.height(4.dp))
                            Text("Hint: ${step.hint}", color = Color(0xFF4A90D9), fontSize = 11.sp)
                        }
                    }
                }
            }

            item {
                Spacer(Modifier.height(8.dp))
                if (session.isComplete) {
                    Button(
                        onClick = onComplete,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = accent),
                    ) {
                        Text("Submit Lab", color = Color(0xFF0A0E1A), fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Terminal — padded above gesture nav bar
        HorizontalDivider(color = Color(0xFF1E2A3A))
        TerminalPanel(
            accentColor = accent,
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
                .padding(8.dp)
                .navigationBarsPadding(),
        )
    }
}

@Composable
private fun CompletedLabContent(state: LabState.Completed, accent: Color, onBack: () -> Unit) {
    val pct = if (state.maxScore == 0) 0 else (state.score * 100) / state.maxScore
    val passed = pct >= 70

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                if (passed) "Lab Passed!" else "Lab Failed",
                color = if (passed) accent else Color(0xFFFF6B6B),
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
            )
            Text(
                "Score: ${state.score} / ${state.maxScore} ($pct%)",
                color = Color.White,
                fontSize = 16.sp,
            )
            val minutes = (state.durationMs / 60000)
            val seconds = (state.durationMs % 60000) / 1000
            Text(
                "Time: ${minutes}m ${seconds}s",
                color = Color(0xFF8892B0),
                fontSize = 13.sp,
            )
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = onBack,
                colors = ButtonDefaults.buttonColors(containerColor = if (passed) accent else Color(0xFF233554)),
            ) {
                Text("Back to Lesson", color = if (passed) Color(0xFF0A0E1A) else Color.White)
            }
        }
    }
}
