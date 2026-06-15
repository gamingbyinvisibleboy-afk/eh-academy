package com.ethicalhacking.feature.lesson.ui

import com.ethicalhacking.core.ui.semantics.stableId
import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ethicalhacking.core.terminal.ConnectionConfig
import com.ethicalhacking.core.terminal.ConnectionStatus
import com.ethicalhacking.core.terminal.TerminalEvent
import com.ethicalhacking.feature.lesson.engine.*
import com.ethicalhacking.feature.terminal.GlobalConnectionViewModel
import com.ethicalhacking.feature.terminal.TerminalViewModel
import kotlinx.coroutines.flow.filterIsInstance

private const val TAG_SCREEN = "LessonScreen"

// ── Entry point ───────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LessonEngineScreen(
    lesson: Lesson,
    onBack: () -> Unit,
    onNext: (() -> Unit)? = null,
) {
    val vm:     LessonEngineViewModel    = hiltViewModel()
    val termVm: TerminalViewModel        = hiltViewModel()
    val connVm: GlobalConnectionViewModel = hiltViewModel()

    val uiState    by vm.uiState.collectAsState()
    val termState  by termVm.state.collectAsState()
    val connState  by connVm.connectionState.collectAsState()
    val isConnected = termState.connectionStatus is ConnectionStatus.Connected

    val keyboardController = LocalSoftwareKeyboardController.current
    val focusRequester     = remember { FocusRequester() }
    val scrollState        = rememberScrollState()

    // Load lesson once
    LaunchedEffect(lesson.id) { vm.loadLesson(lesson) }

    // Sync global SSH connection into the local terminal VM
    LaunchedEffect(connState.status) {
        val st = connState.status
        if (st is ConnectionStatus.Connected) {
            val host = (connState.config as? ConnectionConfig.Ssh)?.host ?: st.host
            val user = st.username
            val id   = (connState.config as? ConnectionConfig.Ssh)?.id ?: ""
            if (id.isNotBlank()) termVm.syncFromGlobal(id, host, user)
        }
    }

    // SSH command results — ViewModel owns correctness evaluation
    LaunchedEffect(Unit) {
        termVm.events.filterIsInstance<TerminalEvent.CommandExecuted>().collect { event ->
            val raw    = event.command.raw.trim()
            val stdout = event.result.stdout.trim()
            val stderr = event.result.stderr.trim()
            Log.d(TAG_SCREEN, "CommandExecuted: cmd='$raw' exitCode=${event.result.exitCode} stdout='${stdout.take(80)}' stderr='${stderr.take(80)}'")

            keyboardController?.hide()

            when {
                // Timeout: exitCode = -1 set by TerminalViewModel
                event.result.exitCode < 0 -> {
                    val msg = stderr.ifBlank { "Command execution failed" }
                    Log.w(TAG_SCREEN, "Routing to setExecutionError: $msg")
                    vm.setExecutionError(msg)
                }
                // Connection error messages captured via OutputType.ERROR → stderrLines
                stderr.contains("timed out", ignoreCase = true) -> {
                    Log.w(TAG_SCREEN, "Timeout message in stderr")
                    vm.setExecutionError("Command execution timed out")
                }
                stderr.contains("Not connected:", ignoreCase = true) ||
                stderr.contains("No active connection", ignoreCase = true) ||
                stderr.contains("SSH connection required", ignoreCase = true) -> {
                    Log.w(TAG_SCREEN, "SSH connection error in stderr: $stderr")
                    vm.setExecutionError("SSH connection required. Tap the connection chip to connect.")
                }
                else -> {
                    val out = buildString {
                        if (stdout.isNotBlank()) append(stdout)
                        if (stderr.isNotBlank()) {
                            if (isNotEmpty()) append("\n")
                            append(stderr)
                        }
                    }
                    vm.onCommandExecuted(raw, out)
                }
            }
        }
    }

    // Scroll to the bottom whenever a new block is revealed — keeps the
    // student's attention on what just appeared rather than the top of the lesson.
    LaunchedEffect(uiState.visibleBlocks.size) {
        if (uiState.visibleBlocks.size > 1) {
            scrollState.animateScrollTo(scrollState.maxValue)
        }
    }

    // Auto-focus the input field when an SSH block becomes active
    LaunchedEffect(uiState.activeBlockId, uiState.phase) {
        if (uiState.phase is BlockPhase.Question &&
            uiState.activeBlock is LessonBlock.Interactive &&
            (uiState.activeBlock as LessonBlock.Interactive).requiresSsh
        ) {
            runCatching { focusRequester.requestFocus() }
        }
    }

    LessonEngineContent(
        title          = lesson.title,
        isConnected    = isConnected,
        connUser       = (termState.connectionStatus as? ConnectionStatus.Connected)?.username,
        uiState        = uiState,
        focusRequester = focusRequester,
        scrollState    = scrollState,
        onBack         = onBack,
        onUpdateInput  = vm::updateInput,
        onSelectChoice = vm::selectChoice,
        onRunCommand   = { termVm.runCommand(it) },
        onRun = {
            val input = uiState.inputText.trim()
            Log.d(TAG_SCREEN, "Run pressed: input='$input' isConnected=$isConnected activeConfigId=${termVm.state.value.activeConfigId}")
            when {
                input.isBlank() -> Log.w(TAG_SCREEN, "Run pressed with blank input — ignored")
                !isConnected -> {
                    Log.w(TAG_SCREEN, "Run pressed but SSH not connected")
                    vm.setExecutionError("SSH connection required. Tap the connection chip to connect.")
                }
                else -> {
                    vm.setRunning()
                    termVm.runCommand(input)
                }
            }
        },
        onCheck    = { vm.submitAnswer() },
        onContinue = { vm.advance() },
        onStart    = { vm.startMission() },
        onRetry    = { vm.retry() },
        onNext     = onNext,
    )
}

/** Stateless lesson UI — tagged "SCREEN.LESSON" for real capture. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun LessonEngineContent(
    title: String,
    isConnected: Boolean,
    connUser: String?,
    uiState: LessonEngineUiState,
    focusRequester: FocusRequester,
    scrollState: androidx.compose.foundation.ScrollState,
    onBack: () -> Unit,
    onUpdateInput: (String) -> Unit,
    onSelectChoice: (Int) -> Unit,
    onRunCommand: (String) -> Unit,
    onRun: () -> Unit,
    onCheck: () -> Unit,
    onContinue: () -> Unit,
    onStart: () -> Unit,
    onRetry: () -> Unit,
    onNext: (() -> Unit)?,
) {
    Scaffold(
        topBar = {
            EngineTopBar(title = title, isConnected = isConnected, connUser = connUser, onBack = onBack)
        },
        containerColor = BgDark,
        modifier = Modifier.stableId("SCREEN.LESSON"),
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding(),
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(scrollState)
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                uiState.visibleBlocks.forEach { block ->
                    RenderBlock(
                        block          = block,
                        uiState        = uiState,
                        focusRequester = focusRequester,
                        isConnected    = isConnected,
                        onUpdateInput  = onUpdateInput,
                        onSelectChoice = onSelectChoice,
                        onRunCommand   = onRunCommand,
                    )
                }
                Spacer(Modifier.height(8.dp))
            }

            ActionArea(
                uiState = uiState, isConnected = isConnected,
                onRun = onRun, onCheck = onCheck, onContinue = onContinue,
                onStart = onStart, onRetry = onRetry, onNext = onNext,
            )
        }
    }
}

// ── Action area ───────────────────────────────────────────────────────────────
//
// The Interactive base class provides requiresSsh, requiresChoice, and hint,
// so ActionArea never needs to switch on specific block types.
// Adding a new interactive block type does NOT require editing this function.

@Composable
internal fun ActionArea(
    uiState: LessonEngineUiState,
    isConnected: Boolean,
    onRun: () -> Unit,
    onCheck: () -> Unit,
    onContinue: () -> Unit,
    onStart: () -> Unit,
    onRetry: () -> Unit,
    onNext: (() -> Unit)?,
) {
    Box(Modifier.fillMaxWidth().stableId("LESSON.ACTION_BAR")) {
        when (val phase = uiState.phase) {
            is BlockPhase.Intro -> BottomButton(
                label = "START MISSION",
                enabled = true,
                onClick = onStart,
                stableTag = "LESSON.ACTION_BAR.START_BUTTON",
            )

            is BlockPhase.Reading -> BottomButton(
                label = "Continue →",
                enabled = true,
                onClick = onContinue,
                stableTag = "LESSON.ACTION_BAR.READ_CONTINUE_BUTTON",
            )

            is BlockPhase.Question -> {
                val block = uiState.activeBlock as? LessonBlock.Interactive ?: return@Box
                // A command can run for real over SSH, or be PRACTICED offline (graded
                // by matching the typed command). So it's never blocked on "no SSH".
                val sshRun = block.requiresSsh && isConnected
                val isReady = when {
                    block.requiresChoice -> uiState.selectedChoice != null
                    else                 -> uiState.inputText.isNotBlank()
                }
                BottomButton(
                    label   = if (sshRun) "Run Command" else "Check Answer",
                    enabled = isReady,
                    onClick = if (sshRun) onRun else onCheck,
                    stableTag = if (sshRun) "LESSON.ACTION_BAR.RUN_BUTTON"
                                else "LESSON.ACTION_BAR.CHECK_BUTTON",
                )
            }

            is BlockPhase.Running -> BottomButton(
                label = "Running…", enabled = false, onClick = {}, isLoading = true,
            )

            is BlockPhase.Correct -> CorrectBar(
                isLastBlock = uiState.activeBlock?.let { active ->
                    uiState.visibleBlocks.lastOrNull { it.isInteractive() }?.id == active.id
                } ?: true,
                onContinue = onContinue,
            )

            is BlockPhase.Incorrect -> IncorrectBar(
                errorOutput = phase.output,
                hint        = (uiState.activeBlock as? LessonBlock.Interactive)?.hint ?: "",
                onRetry     = onRetry,
            )

            is BlockPhase.Complete -> CompletionBar(onNext = onNext)
        }
    }
}

// ── Action area components ────────────────────────────────────────────────────

@Composable
private fun BottomButton(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    isLoading: Boolean = false,
    stableTag: String? = null,
) {
    Button(
        onClick   = onClick,
        enabled   = enabled,
        modifier  = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp).height(54.dp)
            .then(if (stableTag != null) Modifier.stableId(stableTag) else Modifier),
        shape     = RoundedCornerShape(14.dp),
        colors    = ButtonDefaults.buttonColors(
            containerColor         = Accent,
            disabledContainerColor = Color(0xFF1A2535),
        ),
        elevation = ButtonDefaults.buttonElevation(0.dp),
    ) {
        if (isLoading) {
            CircularProgressIndicator(color = Accent.copy(0.6f), modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
            Spacer(Modifier.width(10.dp))
        }
        Text(label, fontSize = 17.sp, fontWeight = FontWeight.Bold,
            color = if (enabled) BgDark else TextMuted)
    }
}

@Composable
private fun CorrectBar(isLastBlock: Boolean, onContinue: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().background(BgOk)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.CheckCircle, null, tint = ColorOk, modifier = Modifier.size(24.dp))
            Text("Correct!", color = ColorOk, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        Button(
            onClick  = onContinue,
            modifier = Modifier.fillMaxWidth().height(52.dp).stableId("LESSON.ACTION_BAR.CONTINUE_BUTTON"),
            shape    = RoundedCornerShape(12.dp),
            colors   = ButtonDefaults.buttonColors(containerColor = ColorOk),
        ) {
            Text(
                if (isLastBlock) "Continue →" else "Next Step →",
                fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFF001A06),
            )
        }
    }
}

@Composable
private fun IncorrectBar(errorOutput: String, hint: String, onRetry: () -> Unit) {
    val isExecutionError = errorOutput.isNotBlank()
    Column(
        modifier = Modifier.fillMaxWidth().background(BgFail)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Cancel, null, tint = ColorFail, modifier = Modifier.size(24.dp))
            Text(
                if (isExecutionError) "Execution Error" else "Incorrect",
                color = ColorFail, fontSize = 18.sp, fontWeight = FontWeight.Bold,
            )
        }
        // Execution error takes priority over hint — both never show simultaneously
        when {
            isExecutionError -> Text(
                errorOutput,
                color = Color(0xFFFFB74D),
                fontSize = 13.sp,
                lineHeight = 19.sp,
            )
            hint.isNotBlank() -> Text(
                hint,
                color = Color(0xFFFFB3B3),
                fontSize = 13.sp,
                lineHeight = 19.sp,
            )
        }
        Button(
            onClick  = onRetry,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape    = RoundedCornerShape(12.dp),
            colors   = ButtonDefaults.buttonColors(containerColor = Color(0xFF3A0008)),
        ) {
            Text("Try Again", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = Color(0xFFFF6B6B))
        }
    }
}

@Composable
private fun CompletionBar(onNext: (() -> Unit)?) {
    Column(
        modifier = Modifier.fillMaxWidth().background(Color(0xFF061509))
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("🎉", fontSize = 20.sp)
            Text("Lesson Complete!", color = Accent, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }
        if (onNext != null) {
            Button(
                onClick  = onNext,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape    = RoundedCornerShape(12.dp),
                colors   = ButtonDefaults.buttonColors(containerColor = Accent),
            ) {
                Text("Next Lesson →", fontSize = 17.sp, fontWeight = FontWeight.Bold, color = BgDark)
            }
        }
    }
}

// ── Top bar ───────────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EngineTopBar(
    title: String,
    isConnected: Boolean,
    connUser: String?,
    onBack: () -> Unit,
) {
    TopAppBar(
        modifier = Modifier.stableId("LESSON.TOPBAR"),
        title = {
            Text(title, color = TextWhite, fontWeight = FontWeight.Bold, fontSize = 15.sp, maxLines = 1)
        },
        navigationIcon = {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Accent) }
        },
        actions = {
            val chipColor = if (isConnected) Accent else Color(0xFFFF6B35)
            Row(
                modifier = Modifier.padding(end = 12.dp)
                    .background(chipColor.copy(0.12f), RoundedCornerShape(20.dp))
                    .border(1.dp, chipColor.copy(0.4f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 10.dp, vertical = 5.dp),
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(6.dp).background(chipColor, CircleShape))
                Text(
                    if (isConnected) (connUser ?: "Connected") else "No SSH",
                    color = chipColor, fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = BgDark),
    )
}
