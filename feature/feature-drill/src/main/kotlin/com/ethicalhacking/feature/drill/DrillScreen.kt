package com.ethicalhacking.feature.drill

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ethicalhacking.core.gamification.model.HeartsState
import com.ethicalhacking.core.ui.semantics.opensId
import com.ethicalhacking.core.ui.semantics.stableId

@Composable
fun DrillScreen(
    courseId: String,
    onBack: () -> Unit,
    onComplete: (xpEarned: Int) -> Unit,
    modifier: Modifier = Modifier,
    vm: DrillViewModel = viewModel(),
) {
    val session by vm.session.collectAsState()
    val input by vm.input.collectAsState()
    val feedback by vm.feedback.collectAsState()
    val hearts by vm.hearts.collectAsState()
    LaunchedEffect(courseId) {
        if (session == null) vm.loadDrills(SAMPLE_DRILLS)
    }
    DrillScreenContent(
        session = session,
        input = input,
        feedback = feedback,
        hearts = hearts,
        onInputChange = vm::onInputChange,
        onSubmit = vm::submit,
        onNext = vm::next,
        onBack = onBack,
        modifier = modifier,
    )
}

/**
 * Stateless content (Playbook C) so portal capture can render the real screen.
 * Tagged "SCREEN.DRILL"; the answered state (feedback card) is the registered
 * variant "SCREEN.DRILL.STATE.FEEDBACK" (captured via [captureId]).
 *
 * Hearts row · scenario card · monospace terminal input · Submit · correct/wrong
 * feedback card with explanation and an XP badge.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrillScreenContent(
    session: DrillSession?,
    input: String,
    feedback: DrillResult?,
    onInputChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onNext: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    hearts: HeartsState = HeartsState(),
    captureId: String = if (feedback != null) "SCREEN.DRILL.STATE.FEEDBACK" else "SCREEN.DRILL",
) {
    val s = session ?: DrillSession(SAMPLE_DRILLS)
    val drill = s.drills.getOrNull(s.current)
    Scaffold(
        modifier = modifier.stableId(captureId),
        topBar = {
            TopAppBar(
                title = { Text("Command Drill", fontWeight = FontWeight.Bold, color = Color(0xFF00FF88)) },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color(0xFF00FF88)) } },
                actions = { HeartsRow(heartsLeft = hearts.current) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A0E1A)),
            )
        },
        containerColor = Color(0xFF0A0E1A),
    ) { padding ->
        if (drill == null) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Drill complete 🎉", color = Color(0xFF00FF88), fontWeight = FontWeight.Bold)
            }
            return@Scaffold
        }
        if (hearts.isEmpty && feedback == null) {
            Column(
                Modifier.fillMaxSize().padding(padding).padding(32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                Text("💔", fontSize = 64.sp)
                Spacer(Modifier.height(16.dp))
                Text("Out of hearts", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color.White)
                Spacer(Modifier.height(8.dp))
                Text(
                    if (hearts.minutesUntilRefill > 0) "Next heart in ${hearts.minutesUntilRefill} min"
                    else "A heart is on its way…",
                    color = Color(0xFF8892B0),
                )
                Spacer(Modifier.height(28.dp))
                Button(
                    onClick = onBack, modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00FF88)),
                ) { Text("Back", color = Color(0xFF0A0E1A), fontWeight = FontWeight.Bold) }
            }
            return@Scaffold
        }
        Column(Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Text(
                "Drill ${s.current + 1} of ${s.drills.size} · ${drill.difficulty.uppercase()}",
                color = Color(0xFF8892B0), fontSize = 12.sp,
            )
            Spacer(Modifier.height(12.dp))

            // Scenario card
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF111827), RoundedCornerShape(12.dp))
                    .border(1.dp, Color(0xFF233554), RoundedCornerShape(12.dp))
                    .padding(16.dp),
            ) {
                Text("SCENARIO", color = Color(0xFF8892B0), fontSize = 10.sp,
                    fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                Spacer(Modifier.height(6.dp))
                Text(drill.scenario, color = Color.White, fontSize = 15.sp, lineHeight = 22.sp)
            }
            Spacer(Modifier.height(16.dp))

            // Monospace terminal input
            Text("$ enter command", color = Color(0xFF00FF88), fontSize = 11.sp,
                fontFamily = FontFamily.Monospace)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = input,
                onValueChange = onInputChange,
                modifier = Modifier.fillMaxWidth().stableId("SCREEN.DRILL.INPUT"),
                textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 15.sp, color = Color(0xFF00FF88)),
                singleLine = true,
                enabled = feedback == null,
                placeholder = { Text("nmap …", fontFamily = FontFamily.Monospace, color = Color(0xFF45506A)) },
                shape = RoundedCornerShape(10.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = Color(0xFF00FF88),
                    unfocusedBorderColor = Color(0xFF233554),
                    focusedContainerColor = Color(0xFF0B1120),
                    unfocusedContainerColor = Color(0xFF0B1120),
                ),
            )
            Spacer(Modifier.height(12.dp))

            if (feedback == null) {
                Button(
                    onClick = onSubmit,
                    enabled = input.isNotBlank(),
                    modifier = Modifier.fillMaxWidth().height(48.dp).opensId("SCREEN.DRILL.STATE.FEEDBACK"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF00FF88),
                        disabledContainerColor = Color(0xFF1A2233),
                    ),
                ) {
                    Text("Submit", color = if (input.isNotBlank()) Color(0xFF0A0E1A) else Color(0xFF8892B0),
                        fontWeight = FontWeight.Bold)
                }
            } else {
                FeedbackCard(feedback = feedback, drill = drill, onNext = onNext)
            }
        }
    }
}

@Composable
private fun HeartsRow(heartsLeft: Int, total: Int = 5) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(end = 12.dp).stableId("SCREEN.DRILL.HEARTS"),
    ) {
        repeat(total) { i ->
            Icon(
                if (i < heartsLeft) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                contentDescription = null,
                tint = if (i < heartsLeft) Color(0xFFFF6B6B) else Color(0xFF3A4660),
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun FeedbackCard(feedback: DrillResult, drill: CommandDrill, onNext: () -> Unit) {
    val correct = feedback.correct
    val accent = if (correct) Color(0xFF00FF88) else Color(0xFFFF6B6B)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(accent.copy(alpha = 0.08f), RoundedCornerShape(12.dp))
            .border(1.dp, accent, RoundedCornerShape(12.dp))
            .padding(16.dp)
            .stableId("SCREEN.DRILL.FEEDBACK"),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(if (correct) "✓ Correct" else "✗ Not quite", color = accent,
                fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Spacer(Modifier.weight(1f))
            if (correct) {
                Text("+${feedback.xpEarned} XP", color = Color(0xFF00FF88),
                    fontWeight = FontWeight.Bold, fontSize = 14.sp)
            }
        }
        Spacer(Modifier.height(8.dp))
        if (!correct) {
            Text("Expected: ${drill.answer}", color = Color(0xFF8892B0), fontSize = 12.sp,
                fontFamily = FontFamily.Monospace)
            Spacer(Modifier.height(6.dp))
        }
        Text(drill.explanation, color = Color(0xFFB7C2D8), fontSize = 13.sp, lineHeight = 19.sp)
        Spacer(Modifier.height(14.dp))
        Button(
            onClick = onNext,
            modifier = Modifier.fillMaxWidth().height(44.dp).opensId("SCREEN.DRILL"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = accent),
        ) {
            Text("Next drill →", color = Color(0xFF0A0E1A), fontWeight = FontWeight.Bold)
        }
    }
}
