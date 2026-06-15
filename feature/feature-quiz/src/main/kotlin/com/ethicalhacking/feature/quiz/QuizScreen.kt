package com.ethicalhacking.feature.quiz

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.ethicalhacking.core.gamification.model.HeartsState
import com.ethicalhacking.core.ui.components.EHProgressBar
import com.ethicalhacking.core.ui.components.HeartsRow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    courseId: String,
    topicId: String,
    accentColor: Color,
    onBack: () -> Unit,
    onFinish: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val vm: QuizViewModel = viewModel()
    val state by vm.state.collectAsState()
    val hearts by vm.hearts.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Quiz", fontWeight = FontWeight.Bold, color = accentColor) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, null, tint = accentColor)
                    }
                },
                actions = {
                    HeartsRow(
                        current = hearts.current,
                        minutesUntilRefill = hearts.minutesUntilRefill,
                        modifier = Modifier.padding(end = 12.dp),
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A0E1A)),
            )
        },
        containerColor = Color(0xFF0A0E1A),
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            AnimatedContent(targetState = state, label = "quiz_state") { s ->
                when (s) {
                    is QuizUiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = accentColor)
                    }
                    is QuizUiState.Error -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
                            Text(s.message, color = Color(0xFF8892B0), textAlign = TextAlign.Center)
                            Spacer(Modifier.height(16.dp))
                            Button(onClick = onBack, colors = ButtonDefaults.buttonColors(containerColor = accentColor)) {
                                Text("Go Back", color = Color.Black)
                            }
                        }
                    }
                    // Block a fresh question when the heart pool is empty (you can
                    // still finish reading an already-answered one).
                    is QuizUiState.Question ->
                        if (hearts.isEmpty && !s.isAnswered) OutOfHeartsCard(hearts, accentColor, onBack)
                        else QuestionCard(s, accentColor, vm::selectAnswer, vm::next)
                    is QuizUiState.Result -> ResultCard(s, accentColor, onFinish)
                }
            }
        }
    }
}

@Composable
private fun QuestionCard(
    state: QuizUiState.Question,
    accent: Color,
    onSelect: (Int) -> Unit,
    onNext: () -> Unit,
) {
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        EHProgressBar(progress = (state.index + 1).toFloat() / state.total, color = accent)
        Spacer(Modifier.height(8.dp))
        Text("${state.index + 1} / ${state.total}", style = MaterialTheme.typography.labelSmall, color = Color(0xFF8892B0))
        Spacer(Modifier.height(20.dp))
        Text(state.question.question, style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(24.dp))
        state.question.options.forEachIndexed { idx, opt ->
            val bgColor = when {
                !state.isAnswered -> Color(0xFF1C2537)
                idx == state.question.correctIndex -> Color(0xFF003319)
                idx == state.selectedOption -> Color(0xFF2D0000)
                else -> Color(0xFF1C2537)
            }
            val borderColor = when {
                !state.isAnswered && state.selectedOption == idx -> accent
                state.isAnswered && idx == state.question.correctIndex -> Color(0xFF00FF88)
                state.isAnswered && idx == state.selectedOption -> Color(0xFFFF4444)
                else -> Color(0xFF233554)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(bgColor)
                    .border(1.dp, borderColor, RoundedCornerShape(12.dp))
                    .clickable(enabled = !state.isAnswered) { onSelect(idx) }
                    .padding(16.dp),
            ) {
                Text(opt, color = Color.White, style = MaterialTheme.typography.bodyLarge)
            }
        }
        if (state.isAnswered && state.question.explanation.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Text(state.question.explanation, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF8892B0),
                modifier = Modifier.background(Color(0xFF111827), RoundedCornerShape(8.dp)).padding(12.dp))
        }
        if (state.isAnswered) {
            Spacer(Modifier.height(16.dp))
            Button(onClick = onNext, modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                shape = RoundedCornerShape(12.dp)) {
                Text(if (state.index + 1 >= state.total) "See Results" else "Next", color = Color.Black, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun OutOfHeartsCard(hearts: HeartsState, accent: Color, onBack: () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(32.dp),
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
            color = Color(0xFF8892B0), textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(28.dp))
        Button(
            onClick = onBack, modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = accent),
            shape = RoundedCornerShape(12.dp),
        ) { Text("Back", color = Color.Black, fontWeight = FontWeight.Bold) }
    }
}

@Composable
private fun ResultCard(state: QuizUiState.Result, accent: Color, onFinish: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(32.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
        Text(if (state.percentage >= 70) "🎉" else "📚", fontSize = 64.sp)
        Spacer(Modifier.height(16.dp))
        Text("${state.percentage}%", fontSize = 48.sp, fontWeight = FontWeight.Bold, color = accent)
        Text("${state.score} / ${state.total} correct", color = Color(0xFF8892B0), modifier = Modifier.padding(top = 8.dp))
        Spacer(Modifier.height(16.dp))
        Text("+${state.xpEarned} XP", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFFD700))
        Spacer(Modifier.height(32.dp))
        Button(onClick = onFinish, modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = accent),
            shape = RoundedCornerShape(12.dp)) {
            Text("Continue", color = Color.Black, fontWeight = FontWeight.Bold)
        }
    }
}
