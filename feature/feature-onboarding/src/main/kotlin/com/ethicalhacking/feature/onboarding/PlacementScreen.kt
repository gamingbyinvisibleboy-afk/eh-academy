package com.ethicalhacking.feature.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.ethicalhacking.core.ui.semantics.opensId
import com.ethicalhacking.core.ui.semantics.stableId

@Composable
fun PlacementScreen(
    onComplete: (startFromCourse: String?) -> Unit,
    modifier: Modifier = Modifier,
    vm: OnboardingViewModel = viewModel(),
) {
    val state by vm.placement.collectAsState()
    PlacementScreenContent(
        state = state,
        onSelect = vm::placementSelect,
        onNext = vm::placementNext,
        onComplete = onComplete,
        modifier = modifier,
    )
}

/**
 * Stateless content (Playbook C) so portal capture can render the real screen.
 * Tagged "SCREEN.PLACEMENT"; the result step is the registered state variant
 * "SCREEN.PLACEMENT.STATE.RESULT" (captured via [captureId]).
 *
 * 10-question placement quiz; the final score maps to a suggested starting
 * course via [suggestCourse] (0–3 pentest, 4–6 network, 7–10 advanced).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlacementScreenContent(
    state: PlacementState,
    onSelect: (Int) -> Unit,
    onNext: () -> Unit,
    onComplete: (startFromCourse: String?) -> Unit,
    modifier: Modifier = Modifier,
    captureId: String = if (state.finished) "SCREEN.PLACEMENT.STATE.RESULT" else "SCREEN.PLACEMENT",
) {
    Scaffold(
        modifier = modifier.stableId(captureId),
        topBar = {
            TopAppBar(
                title = { Text("Placement Test", fontWeight = FontWeight.Bold, color = Color(0xFF00FF88)) },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A0E1A)),
            )
        },
        containerColor = Color(0xFF0A0E1A),
    ) { padding ->
        if (state.finished) {
            PlacementResult(score = state.score, total = state.questions.size,
                onComplete = onComplete, modifier = Modifier.padding(padding))
        } else {
            PlacementQuestionStep(state = state, onSelect = onSelect, onNext = onNext,
                onSkip = { onComplete(null) }, modifier = Modifier.padding(padding))
        }
    }
}

@Composable
private fun PlacementQuestionStep(
    state: PlacementState,
    onSelect: (Int) -> Unit,
    onNext: () -> Unit,
    onSkip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val q = state.questions[state.current]
    val isLast = state.current == state.questions.size - 1
    Column(modifier.fillMaxSize().padding(16.dp)) {
        LinearProgressIndicator(
            progress = { (state.current + 1f) / state.questions.size },
            modifier = Modifier.fillMaxWidth().height(6.dp),
            color = Color(0xFF00FF88),
            trackColor = Color(0xFF1A2233),
        )
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Question ${state.current + 1} of ${state.questions.size}",
                color = Color(0xFF8892B0), fontSize = 12.sp,
            )
            Spacer(Modifier.weight(1f))
            Text(
                q.topic.uppercase(),
                color = Color(0xFF00B4D8), fontSize = 10.sp, fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .border(1.dp, Color(0xFF00B4D8).copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            )
        }
        Spacer(Modifier.height(16.dp))
        Text(
            q.question,
            color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold, lineHeight = 24.sp,
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF111827), RoundedCornerShape(12.dp))
                .border(1.dp, Color(0xFF233554), RoundedCornerShape(12.dp))
                .padding(16.dp),
        )
        Spacer(Modifier.height(16.dp))
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            q.options.forEachIndexed { i, option ->
                val selected = i == state.selected
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .background(
                            if (selected) Color(0xFF00FF88).copy(alpha = 0.08f) else Color(0xFF111827),
                            RoundedCornerShape(12.dp),
                        )
                        .border(
                            1.dp,
                            if (selected) Color(0xFF00FF88) else Color(0xFF233554),
                            RoundedCornerShape(12.dp),
                        )
                        .clickable { onSelect(i) }
                        .padding(14.dp),
                ) {
                    Text(
                        ('A' + i).toString(),
                        color = if (selected) Color(0xFF0A0E1A) else Color(0xFF8892B0),
                        fontWeight = FontWeight.Bold, fontSize = 12.sp, textAlign = TextAlign.Center,
                        modifier = Modifier
                            .size(24.dp)
                            .background(
                                if (selected) Color(0xFF00FF88) else Color(0xFF1A2233),
                                CircleShape,
                            )
                            .wrapContentHeight(),
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        option,
                        color = if (selected) Color(0xFF00FF88) else Color.White,
                        fontSize = 14.sp, lineHeight = 20.sp,
                    )
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = onNext,
            enabled = state.selected >= 0,
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .then(if (isLast) Modifier.opensId("SCREEN.PLACEMENT.STATE.RESULT") else Modifier),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF00FF88),
                disabledContainerColor = Color(0xFF1A2233),
            ),
        ) {
            Text(
                if (isLast) "See My Result" else "Next →",
                color = if (state.selected >= 0) Color(0xFF0A0E1A) else Color(0xFF8892B0),
                fontWeight = FontWeight.Bold,
            )
        }
        TextButton(
            onClick = onSkip,
            modifier = Modifier.align(Alignment.CenterHorizontally).opensId("SCREEN.HOME"),
        ) {
            Text("Skip placement", color = Color(0xFF8892B0), fontSize = 12.sp)
        }
    }
}

@Composable
private fun PlacementResult(
    score: Int,
    total: Int,
    onComplete: (startFromCourse: String?) -> Unit,
    modifier: Modifier = Modifier,
) {
    val suggestion = suggestCourse(score)
    Column(
        modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("📊", fontSize = 56.sp)
        Spacer(Modifier.height(16.dp))
        Text("Your score", color = Color(0xFF8892B0), fontSize = 13.sp)
        Text(
            "$score / $total",
            color = Color(0xFF00FF88), fontSize = 44.sp, fontWeight = FontWeight.Bold,
            fontFamily = FontFamily.Monospace,
        )
        Spacer(Modifier.height(24.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF111827), RoundedCornerShape(12.dp))
                .border(1.dp, Color(0xFF00FF88).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                .padding(16.dp),
        ) {
            Text(
                "SUGGESTED START", color = Color(0xFF8892B0), fontSize = 10.sp,
                fontWeight = FontWeight.Bold, letterSpacing = 1.sp,
            )
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(suggestion.icon, fontSize = 28.sp, modifier = Modifier.padding(end = 10.dp))
                Text(suggestion.title, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 17.sp)
            }
            Spacer(Modifier.height(6.dp))
            Text(suggestion.blurb, color = Color(0xFF8892B0), fontSize = 13.sp, lineHeight = 19.sp)
        }
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = { onComplete(suggestion.courseId) },
            modifier = Modifier.fillMaxWidth().height(48.dp).opensId("SCREEN.HOME"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00FF88)),
        ) {
            Text("Start with ${suggestion.title}", color = Color(0xFF0A0E1A), fontWeight = FontWeight.Bold)
        }
        TextButton(onClick = { onComplete(null) }) {
            Text("I'll choose myself", color = Color(0xFF8892B0), fontSize = 12.sp)
        }
    }
}
