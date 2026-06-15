package com.ethicalhacking.feature.lesson

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ethicalhacking.core.terminal.ConnectionConfig
import com.ethicalhacking.core.terminal.ConnectionStatus
import com.ethicalhacking.core.terminal.TerminalEvent
import com.ethicalhacking.feature.terminal.GlobalConnectionViewModel
import com.ethicalhacking.feature.terminal.TerminalViewModel
import kotlinx.coroutines.flow.filterIsInstance

// ── Colours ──────────────────────────────────────────────────────────────────

private val Accent     = Color(0xFF00FF88)
private val BgDark     = Color(0xFF0A0E1A)
private val BgCard     = Color(0xFF111827)
private val BgCode     = Color(0xFF0D1626)
private val TextMuted  = Color(0xFF8892B0)
private val BorderDim  = Color(0xFF1E2A3A)
private val ColorCorrect   = Color(0xFF00C853)
private val ColorIncorrect = Color(0xFFFF1744)
private val BgCorrect      = Color(0xFF071A0D)
private val BgIncorrect    = Color(0xFF1A0507)

// ── Phase state machine ───────────────────────────────────────────────────────

private sealed class Phase {
    data object Question : Phase()
    data object Running : Phase()
    data class Result(
        val userInput: String,
        val output: String,
        val isCorrect: Boolean,
    ) : Phase()
}

// ── Screen ────────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PracticeLessonScreen(
    lesson: PracticeLesson,
    onBack: () -> Unit,
    onPrevious: (() -> Unit)? = null,
    onNext: (() -> Unit)? = null,
) {
    val vm: PracticeLessonViewModel = hiltViewModel()
    val termVm: TerminalViewModel = hiltViewModel()
    val connVm: GlobalConnectionViewModel = hiltViewModel()

    val termState        by termVm.state.collectAsState()
    val connState        by connVm.connectionState.collectAsState()
    val isConnected      = termState.connectionStatus is ConnectionStatus.Connected

    var currentCmdIdx by remember { mutableIntStateOf(0) }
    var phase by remember { mutableStateOf<Phase>(Phase.Question) }
    var inputText by remember { mutableStateOf("") }

    val currentSpec   = lesson.commands.getOrNull(currentCmdIdx)
    val totalCmds     = lesson.commands.size
    val isLastCmd     = currentCmdIdx >= lesson.commands.lastIndex

    val focusRequester    = remember { FocusRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    val scrollState       = rememberScrollState()

    // ── Sync global SSH connection into this screen's terminal VM ─────────────
    LaunchedEffect(connState.status) {
        val st = connState.status
        if (st is ConnectionStatus.Connected) {
            val host = (connState.config as? ConnectionConfig.Ssh)?.host ?: st.host
            val user = st.username
            val id   = (connState.config as? ConnectionConfig.Ssh)?.id ?: ""
            if (id.isNotBlank()) termVm.syncFromGlobal(id, host, user)
        }
    }

    // ── Handle command execution result ───────────────────────────────────────
    LaunchedEffect(Unit) {
        termVm.events.filterIsInstance<TerminalEvent.CommandExecuted>().collect { event ->
            val raw    = event.command.raw.trim()
            val stdout = event.result.stdout.trim()
            val stderr = event.result.stderr.trim()
            val combined = listOf(stdout, stderr).filter { it.isNotBlank() }.joinToString("\n")

            // Persist progress (async — VM handles DataStore write)
            vm.onCommandExecuted(raw, stdout, stderr, lesson.commands)

            // Compute correctness synchronously — don't wait for commandStatuses StateFlow
            val spec      = lesson.commands.getOrNull(currentCmdIdx)
            val isCorrect = spec != null &&
                commandMatchesSpec(raw, spec.command) &&
                (spec.expectedOutputContains.isEmpty() ||
                    spec.expectedOutputContains.all { expected ->
                        combined.contains(expected, ignoreCase = true)
                    })

            keyboardController?.hide()
            phase = Phase.Result(
                userInput = raw,
                output    = combined.ifBlank { "(no output)" },
                isCorrect = isCorrect,
            )
        }
    }

    // ── Auto-focus input field when entering Question phase ───────────────────
    LaunchedEffect(currentCmdIdx, phase) {
        if (phase is Phase.Question) {
            inputText = ""
            runCatching { focusRequester.requestFocus() }
        }
    }

    // ── Scroll to top when advancing to a new command step ───────────────────
    LaunchedEffect(currentCmdIdx) {
        scrollState.scrollTo(0)
    }

    // ── Handlers ──────────────────────────────────────────────────────────────
    fun runCommand() {
        val text = inputText.trim()
        if (text.isBlank() || !isConnected || phase !is Phase.Question) return
        phase = Phase.Running
        termVm.runCommand(text)
    }

    fun handleContinue() {
        if (!isLastCmd) {
            currentCmdIdx++
            phase = Phase.Question
        } else {
            onNext?.invoke()
        }
    }

    fun handleRetry() {
        phase = Phase.Question
    }

    // ── Layout ────────────────────────────────────────────────────────────────
    Scaffold(
        topBar = {
            LessonTopBar(
                lessonTitle = lesson.title,
                stepLabel   = if (totalCmds > 1) "Step ${currentCmdIdx + 1} of $totalCmds" else null,
                isConnected = isConnected,
                connUser    = (termState.connectionStatus as? ConnectionStatus.Connected)?.username,
                onBack      = onBack,
            )
        },
        containerColor = BgDark,
    ) { innerPadding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),         // shrinks when keyboard opens — keeps button above keyboard
        ) {

            // ── Scrollable content ────────────────────────────────────────
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {

                // Explanation card (title + concept + example)
                ExplanationCard(lesson)

                HorizontalDivider(color = BorderDim)

                // Step indicator for multi-command lessons
                if (totalCmds > 1 && currentSpec != null) {
                    StepIndicator(
                        current = currentCmdIdx + 1,
                        total   = totalCmds,
                        label   = currentSpec.description,
                    )
                }

                // Task question — what we're asking the student to do
                val questionText = when {
                    totalCmds == 1 -> lesson.task
                    currentCmdIdx == 0 -> lesson.task
                    currentSpec != null -> currentSpec.description
                        .replaceFirstChar { it.uppercaseChar() }
                        .let { if (!it.endsWith(".") && !it.endsWith("!")) "$it." else it }
                    else -> lesson.task
                }
                TaskQuestion(text = questionText, hint = lesson.hint.takeIf { currentCmdIdx == 0 })

                // Phase-specific content
                when (val p = phase) {
                    is Phase.Question, is Phase.Running -> {
                        CommandInputField(
                            value          = inputText,
                            onValueChange  = { inputText = it },
                            onGo           = { runCommand() },
                            focusRequester = focusRequester,
                            isEnabled      = isConnected && phase is Phase.Question,
                            isRunning      = phase is Phase.Running,
                        )
                        if (!isConnected) {
                            SshWarningRow()
                        }
                    }
                    is Phase.Result -> {
                        ResultOutputCard(input = p.userInput, output = p.output)
                    }
                }

                // Bottom padding so content doesn't hide behind the feedback panel
                Spacer(Modifier.height(4.dp))
            }

            // ── Pinned action area (stays above keyboard) ─────────────────
            when (val p = phase) {
                is Phase.Question -> RunButton(
                    enabled  = inputText.isNotBlank() && isConnected,
                    onClick  = { runCommand() },
                    label    = if (isConnected) "Run Command" else "SSH not connected",
                )
                is Phase.Running  -> RunButton(
                    enabled   = false,
                    onClick   = {},
                    label     = "Running…",
                    isLoading = true,
                )
                is Phase.Result   -> {
                    if (p.isCorrect) {
                        CorrectPanel(
                            isLastCommand = isLastCmd,
                            explanation   = currentSpec?.description ?: "",
                            onContinue    = { handleContinue() },
                        )
                    } else {
                        IncorrectPanel(
                            hint      = lesson.hint.ifBlank {
                                currentSpec?.let { "The correct command is:  ${it.command}" }
                                    ?: "Check the example above and try again."
                            },
                            onRetry   = { handleRetry() },
                        )
                    }
                }
            }
        }
    }
}

// ── Explanation card ──────────────────────────────────────────────────────────

@Composable
private fun ExplanationCard(lesson: PracticeLesson) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {

        // Lesson title
        Text(
            text       = lesson.title,
            color      = Color.White,
            fontSize   = 22.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 28.sp,
        )

        // Explanation text
        Text(
            text       = lesson.explanation,
            color      = Color(0xFFCDD6F4),
            fontSize   = 15.sp,
            lineHeight = 23.sp,
        )

        // Example block: syntax + optional examples
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(BgCode, RoundedCornerShape(12.dp))
                .border(1.dp, BorderDim, RoundedCornerShape(12.dp))
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                "EXAMPLE",
                color        = TextMuted,
                fontSize     = 10.sp,
                fontWeight   = FontWeight.Bold,
                letterSpacing = 1.5.sp,
            )
            // Syntax lines
            lesson.syntax.lines().forEach { line ->
                Text(
                    text       = line,
                    color      = Accent,
                    fontSize   = 16.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.SemiBold,
                )
            }
            // Examples / expected output (if any)
            if (lesson.examples.isNotEmpty()) {
                HorizontalDivider(color = BorderDim)
                Text(
                    "USAGE",
                    color        = TextMuted,
                    fontSize     = 10.sp,
                    fontWeight   = FontWeight.Bold,
                    letterSpacing = 1.5.sp,
                )
                lesson.examples.forEach { ex ->
                    Text(
                        text       = ex,
                        color      = Color(0xFFB0C4D8),
                        fontSize   = 13.sp,
                        fontFamily = FontFamily.Monospace,
                        lineHeight = 19.sp,
                    )
                }
            }
        }
    }
}

// ── Step indicator for multi-command lessons ──────────────────────────────────

@Composable
private fun StepIndicator(current: Int, total: Int, label: String) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment     = Alignment.CenterVertically,
    ) {
        // Step bubble
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(Accent.copy(0.15f), CircleShape)
                .border(1.5.dp, Accent.copy(0.5f), CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "$current",
                color      = Accent,
                fontSize   = 12.sp,
                fontWeight = FontWeight.Bold,
            )
        }
        Column {
            Text(
                "Step $current of $total",
                color      = Accent,
                fontSize   = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp,
            )
            if (label.isNotBlank()) {
                Text(label, color = TextMuted, fontSize = 12.sp)
            }
        }
    }
}

// ── Task question ─────────────────────────────────────────────────────────────

@Composable
private fun TaskQuestion(text: String, hint: String?) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            "YOUR TASK",
            color        = Color(0xFF64B5F6),
            fontSize     = 10.sp,
            fontWeight   = FontWeight.Bold,
            letterSpacing = 1.5.sp,
        )
        Text(
            text       = text,
            color      = Color.White,
            fontSize   = 17.sp,
            fontWeight = FontWeight.Medium,
            lineHeight  = 25.sp,
        )
        if (!hint.isNullOrBlank()) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment     = Alignment.CenterVertically,
            ) {
                Icon(
                    Icons.Default.Lightbulb,
                    null,
                    tint     = Color(0xFFFFD700),
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    hint,
                    color    = TextMuted,
                    fontSize = 12.sp,
                )
            }
        }
    }
}

// ── Command input field ───────────────────────────────────────────────────────

@Composable
private fun CommandInputField(
    value: String,
    onValueChange: (String) -> Unit,
    onGo: () -> Unit,
    focusRequester: FocusRequester,
    isEnabled: Boolean,
    isRunning: Boolean,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgCard, RoundedCornerShape(14.dp))
            .border(2.dp, if (isEnabled) Accent.copy(0.5f) else BorderDim, RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment     = Alignment.CenterVertically,
    ) {
        Text(
            "$",
            color      = if (isEnabled) Accent else TextMuted,
            fontSize   = 20.sp,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
        )

        BasicTextField(
            value         = value,
            onValueChange = onValueChange,
            modifier      = Modifier
                .weight(1f)
                .focusRequester(focusRequester),
            textStyle     = TextStyle(
                color      = Color.White,
                fontSize   = 19.sp,
                fontFamily = FontFamily.Monospace,
            ),
            cursorBrush     = SolidColor(Accent),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
            keyboardActions = KeyboardActions(onGo = { onGo() }),
            singleLine      = true,
            enabled         = isEnabled,
            decorationBox   = { innerTextField ->
                if (value.isEmpty()) {
                    Text(
                        text       = if (isEnabled) "type command here…" else "connect SSH to practice",
                        color      = TextMuted.copy(0.45f),
                        fontSize   = 19.sp,
                        fontFamily = FontFamily.Monospace,
                    )
                }
                innerTextField()
            },
        )

        if (isRunning) {
            CircularProgressIndicator(
                color       = Accent,
                modifier    = Modifier.size(22.dp),
                strokeWidth = 2.5.dp,
            )
        }
    }
}

// ── SSH warning (when not connected) ─────────────────────────────────────────

@Composable
private fun SshWarningRow() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF1A0D00), RoundedCornerShape(10.dp))
            .border(1.dp, Color(0xFFFFD700).copy(0.35f), RoundedCornerShape(10.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment     = Alignment.CenterVertically,
    ) {
        Icon(Icons.Default.Warning, null, tint = Color(0xFFFFD700), modifier = Modifier.size(16.dp))
        Text(
            "Tap the chip in the top bar to connect SSH",
            color    = Color(0xFFFFD700),
            fontSize = 12.sp,
        )
    }
}

// ── Result output card ────────────────────────────────────────────────────────

@Composable
private fun ResultOutputCard(input: String, output: String) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgCard, RoundedCornerShape(12.dp))
            .border(1.dp, BorderDim, RoundedCornerShape(12.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        // What the user typed
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                "YOU TYPED",
                color        = TextMuted,
                fontSize     = 10.sp,
                fontWeight   = FontWeight.Bold,
                letterSpacing = 1.5.sp,
            )
            Text(
                "$ $input",
                modifier   = Modifier
                    .fillMaxWidth()
                    .background(BgCode, RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                color      = Accent,
                fontSize   = 15.sp,
                fontFamily = FontFamily.Monospace,
            )
        }

        // Command output
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                "OUTPUT",
                color        = TextMuted,
                fontSize     = 10.sp,
                fontWeight   = FontWeight.Bold,
                letterSpacing = 1.5.sp,
            )
            Text(
                output,
                modifier   = Modifier
                    .fillMaxWidth()
                    .background(BgCode, RoundedCornerShape(8.dp))
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                color      = Color(0xFFB0C4D8),
                fontSize   = 14.sp,
                fontFamily = FontFamily.Monospace,
                lineHeight  = 21.sp,
            )
        }
    }
}

// ── Run command button ────────────────────────────────────────────────────────

@Composable
private fun RunButton(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    isLoading: Boolean = false,
) {
    Button(
        onClick  = onClick,
        enabled  = enabled,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .height(54.dp),
        shape  = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor         = Accent,
            disabledContainerColor = Color(0xFF1A2535),
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                color       = Accent.copy(0.6f),
                modifier    = Modifier.size(20.dp),
                strokeWidth = 2.dp,
            )
            Spacer(Modifier.width(10.dp))
        }
        Text(
            text       = label,
            fontSize   = 17.sp,
            fontWeight = FontWeight.Bold,
            color      = if (enabled) BgDark else TextMuted,
        )
    }
}

// ── Correct feedback panel ────────────────────────────────────────────────────

@Composable
private fun CorrectPanel(
    isLastCommand: Boolean,
    explanation: String,
    onContinue: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgCorrect)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Title row
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment     = Alignment.CenterVertically,
        ) {
            Icon(Icons.Default.CheckCircle, null, tint = ColorCorrect, modifier = Modifier.size(24.dp))
            Text("Correct!", color = ColorCorrect, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        // Description of what they did
        if (explanation.isNotBlank()) {
            Text(
                explanation,
                color      = ColorCorrect.copy(0.75f),
                fontSize   = 13.sp,
                lineHeight = 19.sp,
            )
        }
        // Continue button
        Button(
            onClick  = onContinue,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape  = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ColorCorrect),
        ) {
            Text(
                text       = if (isLastCommand) "Continue →" else "Next Step →",
                fontSize   = 17.sp,
                fontWeight = FontWeight.Bold,
                color      = Color(0xFF001A06),
            )
        }
    }
}

// ── Incorrect feedback panel ──────────────────────────────────────────────────

@Composable
private fun IncorrectPanel(
    hint: String,
    onRetry: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgIncorrect)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment     = Alignment.CenterVertically,
        ) {
            Icon(Icons.Default.Cancel, null, tint = ColorIncorrect, modifier = Modifier.size(24.dp))
            Text("Incorrect", color = ColorIncorrect, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        if (hint.isNotBlank()) {
            Text(
                hint,
                color      = Color(0xFFFFB3B3),
                fontSize   = 13.sp,
                lineHeight = 19.sp,
            )
        }
        Button(
            onClick  = onRetry,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape  = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF3A0008)),
        ) {
            Text("Try Again", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF6B6B))
        }
    }
}

// ── Top app bar ───────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun LessonTopBar(
    lessonTitle: String,
    stepLabel: String?,
    isConnected: Boolean,
    connUser: String?,
    onBack: () -> Unit,
) {
    TopAppBar(
        title = {
            Column {
                Text(
                    lessonTitle,
                    color      = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize   = 15.sp,
                    maxLines   = 1,
                )
                if (stepLabel != null) {
                    Text(stepLabel, color = Accent, fontSize = 11.sp)
                }
            }
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, null, tint = Accent)
            }
        },
        actions = {
            // SSH status chip
            val chipColor = if (isConnected) Accent else Color(0xFFFF6B35)
            Row(
                modifier = Modifier
                    .padding(end = 12.dp)
                    .background(chipColor.copy(0.12f), RoundedCornerShape(20.dp))
                    .border(1.dp, chipColor.copy(0.4f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment     = Alignment.CenterVertically,
            ) {
                Box(modifier = Modifier.size(6.dp).background(chipColor, CircleShape))
                Text(
                    text       = if (isConnected) (connUser ?: "Connected") else "No SSH",
                    color      = chipColor,
                    fontSize   = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = BgDark),
    )
}

// ── Command matching (mirrors PracticeLessonViewModel logic) ──────────────────

private fun commandMatchesSpec(executed: String, specCommand: String): Boolean {
    val e = executed.trim()
    val s = specCommand.trim()
    return e == s ||
        e.startsWith("$s ") ||
        e.startsWith("$s\t") ||
        (s.contains("&&") && e == s) ||
        (e.split(" ")[0] == s.split(" ")[0] && e.startsWith(s))
}
