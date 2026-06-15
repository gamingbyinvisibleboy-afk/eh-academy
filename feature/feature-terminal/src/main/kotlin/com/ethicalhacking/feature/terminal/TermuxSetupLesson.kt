package com.ethicalhacking.feature.terminal

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ethicalhacking.core.terminal.CommandTestResult
import com.ethicalhacking.core.terminal.ConnectionTestReport
import com.ethicalhacking.core.terminal.GlobalConnectionState
import com.ethicalhacking.core.terminal.VerificationReport
import com.ethicalhacking.core.ui.semantics.stableId

private val GREEN  = Color(0xFF00FF88)
private val BG     = Color(0xFF0A0E1A)
private val CARD   = Color(0xFF111827)
private val BORDER = Color(0xFF1E2A3A)
private val MUTED  = Color(0xFF8892B0)
private val MONO   = FontFamily.Monospace

// ─────────────────────────────────────────────────────────────────────────────
// Entry point
// ─────────────────────────────────────────────────────────────────────────────

/** All lesson interactions in one bundle so the stateless content (and its
 *  nested step composables) stay decoupled from the ViewModel. */
class TermuxSetupActions(
    val goBack: () -> Unit = {},
    val goNext: () -> Unit = {},
    val disconnect: () -> Unit = {},
    val fillTermuxDefaults: () -> Unit = {},
    val setHost: (String) -> Unit = {},
    val setPort: (String) -> Unit = {},
    val setUsername: (String) -> Unit = {},
    val setPassword: (String) -> Unit = {},
    val connect: () -> Unit = {},
    val runConnectionTest: () -> Unit = {},
    val retryTest: () -> Unit = {},
    val runPracticeCommand: (PracticeCommand) -> Unit = {},
)

@Composable
fun TermuxSetupLesson(
    onBack: () -> Unit,
    onComplete: () -> Unit,
    vm: TermuxSetupViewModel = hiltViewModel(),
) {
    val state by vm.state.collectAsState()
    val connState by vm.connectionState.collectAsState()
    TermuxSetupLessonContent(
        state = state,
        connState = connState,
        actions = TermuxSetupActions(
            goBack = vm::goBack, goNext = vm::goNext,
            disconnect = vm::disconnect, fillTermuxDefaults = vm::fillTermuxDefaults,
            setHost = vm::setHost, setPort = vm::setPort,
            setUsername = vm::setUsername, setPassword = vm::setPassword,
            connect = vm::connect, runConnectionTest = vm::runConnectionTest,
            retryTest = vm::retryTest, runPracticeCommand = vm::runPracticeCommand,
        ),
        onBack = onBack,
        onComplete = onComplete,
    )
}

/**
 * Stateless content (Playbook C) so portal capture can render the real screen.
 * Tagged "SCREEN.TERMUX_SETUP".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TermuxSetupLessonContent(
    state: TermuxSetupState,
    connState: GlobalConnectionState,
    actions: TermuxSetupActions,
    onBack: () -> Unit,
    onComplete: () -> Unit,
    modifier: Modifier = Modifier,
) {

    Scaffold(
        modifier = modifier.stableId("SCREEN.TERMUX_SETUP"),
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                "Termux SSH Setup",
                                color = GREEN, fontWeight = FontWeight.Bold, fontSize = 16.sp,
                            )
                            Text(
                                "Step ${state.currentStep.index} of 9 · ${state.currentStep.title}",
                                color = MUTED, fontSize = 11.sp,
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, null, tint = GREEN)
                        }
                    },
                    actions = {
                        // Live connection chip in setup header
                        ConnectionStatusChip(
                            state = connState,
                            onClick = {},
                            modifier = Modifier.padding(end = 8.dp),
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = BG),
                )
                // Progress bar
                LinearProgressIndicator(
                    progress = { state.currentStep.progress },
                    modifier = Modifier.fillMaxWidth(),
                    color = GREEN,
                    trackColor = BORDER,
                )
            }
        },
        bottomBar = {
            BottomNavBar(
                step = state.currentStep,
                canAdvance = canAdvance(state, connState),
                isConnecting = state.isConnecting,
                isLessonComplete = state.lessonComplete,
                onBack  = actions.goBack,
                onNext  = actions.goNext,
                onComplete = onComplete,
            )
        },
        containerColor = BG,
    ) { padding ->
        AnimatedContent(
            targetState = state.currentStep,
            transitionSpec = {
                slideInHorizontally { it } + fadeIn() togetherWith
                        slideOutHorizontally { -it } + fadeOut()
            },
            label = "step_content",
            modifier = Modifier.fillMaxSize().padding(padding),
        ) { step ->
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                StepHeader(step)
                when (step) {
                    SetupStep.INSTALL_TERMUX   -> StepInstallTermux()
                    SetupStep.INSTALL_OPENSSH  -> StepInstallOpenSSH()
                    SetupStep.CONFIGURE_SSH    -> StepConfigureSsh()
                    SetupStep.START_SERVER     -> StepStartServer()
                    SetupStep.FIND_DETAILS     -> StepFindDetails()
                    SetupStep.CONNECT          -> StepConnect(state, connState, actions)
                    SetupStep.TEST             -> StepTest(state, actions)
                    SetupStep.PRACTICE         -> StepPractice(state, actions)
                    SetupStep.COMPLETE         -> StepComplete(state, onComplete)
                }
                Spacer(Modifier.height(24.dp))
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Step 1 — Install Termux
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun StepInstallTermux() {
    InfoCard(
        title = "What is Termux?",
        body  = "Termux is a free Android terminal emulator that gives you a full Linux environment on your phone — no root needed. We use it to practice real hacking commands.",
    )
    InstallSteps(listOf(
        "1. Open Google Play Store or F-Droid",
        "2. Search for \"Termux\" and install it",
        "3. Open Termux — allow storage permission if asked",
        "4. Wait for the package manager to initialize",
    ))
    SectionLabel("Run these commands inside Termux to update packages:")
    CodeBlock("pkg update", copyable = true)
    CodeBlock("pkg upgrade", copyable = true)
    WarningCard("If asked 'Do you want to continue? [Y/n]' — type Y and press Enter.")
}

// ─────────────────────────────────────────────────────────────────────────────
// Step 2 — Install OpenSSH
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun StepInstallOpenSSH() {
    InfoCard(
        title = "What is OpenSSH?",
        body  = "OpenSSH turns Termux into an SSH server. The app will connect to it and execute commands securely — exactly like a real penetration tester connecting to a remote server.",
    )
    SectionLabel("Install OpenSSH in Termux:")
    CodeBlock("pkg install openssh", copyable = true)
    InstallSteps(listOf(
        "Type Y and press Enter when asked",
        "Wait for the download to finish",
        "You'll see 'Processing…' — that's normal",
    ))
    InfoCard(
        title = "Why OpenSSH?",
        body  = "SSH (Secure Shell) is the industry standard for secure remote access. Every ethical hacking lab, cloud server, and DevOps environment uses it. You'll use it daily in your career.",
        accent = Color(0xFF4A90D9),
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// Step 3 — Configure SSH
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun StepConfigureSsh() {
    InfoCard(
        title = "Set a Password",
        body  = "OpenSSH on Termux uses your Unix password for authentication. You'll create one now — this is the password you'll enter in the app.",
    )
    SectionLabel("Set your SSH password:")
    CodeBlock("passwd", copyable = true)
    InstallSteps(listOf(
        "Termux will ask: 'New password:'",
        "Type your password (nothing shows — that's normal)",
        "Press Enter, then re-enter to confirm",
        "Remember this password — you'll need it in Step 6",
    ))
    WarningCard("Use a simple password (e.g. 'hack123') — this is for local practice only, not for a real server.")
}

// ─────────────────────────────────────────────────────────────────────────────
// Step 4 — Start SSH Server
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun StepStartServer() {
    InfoCard(
        title = "Start the SSH Daemon",
        body  = "The SSH daemon (sshd) is a background process that listens for incoming connections. Once started, our app can connect to it on port 8022.",
    )
    SectionLabel("Start the SSH server:")
    CodeBlock("sshd", copyable = true)
    SectionLabel("Verify it's running:")
    CodeBlock("ps aux | grep sshd", copyable = true)
    ExpectedOutputCard(
        label    = "Expected output:",
        expected = "You should see a line containing 'sshd' — that means the server is active.",
        sample   = "u0_a0   1234  0.0  0.1  ...  sshd",
    )
    InstallSteps(listOf(
        "If you see 'sshd' in the output — great, it's running!",
        "If nothing appears — run 'sshd' again",
        "Termux's SSH server listens on port 8022 (not the usual 22)",
    ))
}

// ─────────────────────────────────────────────────────────────────────────────
// Step 5 — Find Connection Details
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun StepFindDetails() {
    InfoCard(
        title = "Find Your Credentials",
        body  = "The app needs your device's local IP address and username to connect. Run these two commands in Termux to find them.",
    )
    SectionLabel("Get your username:")
    CodeBlock("whoami", copyable = true)
    ExpectedOutputCard(
        label    = "Expected output:",
        expected = "Your Termux username — typically u0_a0 (but may differ).",
        sample   = "u0_a0",
    )
    SectionLabel("Get your IP address:")
    CodeBlock("ip addr", copyable = true)
    ExpectedOutputCard(
        label    = "Look for lines like:",
        expected = "Find an 'inet' line under wlan0 — that's your WiFi IP.",
        sample   = "inet 192.168.1.105/24  brd 192.168.1.255 scope global wlan0",
    )
    InfoCard(
        title = "Connection Summary",
        body  = "Port: 8022 (always fixed for Termux)\nHost: Your inet IP from wlan0\nUsername: Output of whoami\nPassword: What you set in Step 3",
        accent = GREEN,
        mono = true,
    )
}

// ─────────────────────────────────────────────────────────────────────────────
// Step 6 — Connect from App
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun StepConnect(
    state: TermuxSetupState,
    connState: GlobalConnectionState,
    actions: TermuxSetupActions,
) {
    val isConnected = connState.status is com.ethicalhacking.core.terminal.ConnectionStatus.Connected

    if (isConnected) {
        SuccessCard(
            title  = "Connected!",
            detail = "${connState.username}@${connState.displayAddress}",
            extra  = "Tap Next to run the connection test.",
        )
        OutlinedButton(
            onClick = actions.disconnect,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF6B6B)),
            border = ButtonDefaults.outlinedButtonBorder.copy(
                brush = androidx.compose.ui.graphics.SolidColor(Color(0xFFFF6B6B).copy(0.4f))
            ),
        ) { Text("Disconnect") }
        return
    }

    InfoCard(
        title = "Enter Your Credentials",
        body  = "Use the connection details you found in Step 5. Tap 'Fill Termux Defaults' if you're on the same device.",
    )

    // Termux preset button
    Button(
        onClick = actions.fillTermuxDefaults,
        modifier = Modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D2137)),
        shape = RoundedCornerShape(10.dp),
    ) {
        Text("📱  Fill Termux Defaults  (127.0.0.1 : 8022)", color = GREEN, fontSize = 13.sp)
    }

    // Form
    SetupField("Host / IP Address", state.host, actions.setHost, "192.168.1.x or 127.0.0.1")
    SetupField("Port", state.port, actions.setPort, "8022", keyboard = KeyboardType.Number)
    SetupField("Username", state.username, actions.setUsername, "u0_a0 (from whoami)")
    SetupField("Password", state.password, actions.setPassword, "Your passwd", isPassword = true)

    state.connectError?.let { err ->
        Row(
            Modifier.fillMaxWidth().background(Color(0xFF2D1B1B), RoundedCornerShape(8.dp)).padding(10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Default.Close, null, tint = Color(0xFFFF6B6B), modifier = Modifier.size(16.dp))
            Text(err, color = Color(0xFFFF6B6B), fontSize = 12.sp)
        }
    }

    Button(
        onClick = actions.connect,
        modifier = Modifier.fillMaxWidth().height(50.dp),
        enabled = state.connectFormValid && !state.isConnecting,
        colors = ButtonDefaults.buttonColors(
            containerColor = GREEN,
            disabledContainerColor = Color(0xFF1A2A1A),
        ),
        shape = RoundedCornerShape(12.dp),
    ) {
        if (state.isConnecting) {
            CircularProgressIndicator(Modifier.size(18.dp), color = BG, strokeWidth = 2.dp)
            Spacer(Modifier.width(8.dp))
            Text("Connecting…", color = BG, fontWeight = FontWeight.Bold)
        } else {
            Text("Connect to Termux", color = BG, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Step 7 — Connection Test
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun StepTest(state: TermuxSetupState, actions: TermuxSetupActions) {
    InfoCard(
        title = "Automatic Verification",
        body  = "The app will run 4 commands through your SSH connection and verify the output. All must pass to continue.",
    )

    when {
        state.isTesting -> {
            Box(Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    CircularProgressIndicator(color = GREEN, modifier = Modifier.size(40.dp))
                    Text("Running test commands…", color = MUTED, fontSize = 13.sp)
                }
            }
        }
        state.testReport == null -> {
            Button(
                onClick = actions.runConnectionTest,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = GREEN),
            ) { Text("Run Connection Test", color = BG, fontWeight = FontWeight.Bold) }
        }
        else -> {
            TestResults(state.testReport!!, actions)
        }
    }
}

@Composable
private fun TestResults(report: ConnectionTestReport, actions: TermuxSetupActions) {
    val allPassed = report.allPassed

    if (allPassed) {
        SuccessCard(
            title  = "All Tests Passed!",
            detail = "${report.passCount}/4 commands successful",
            extra  = "Your Termux SSH connection is fully operational.",
        )
    } else {
        Row(
            Modifier.fillMaxWidth().background(Color(0xFF2D1B1B), RoundedCornerShape(10.dp)).padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("⚠", fontSize = 20.sp)
            Column {
                Text("${report.failCount} test(s) failed", color = Color(0xFFFF6B6B), fontWeight = FontWeight.Bold)
                Text("Check that sshd is running in Termux and retry.", color = MUTED, fontSize = 12.sp)
            }
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        report.results.forEach { result -> TestCommandRow(result) }
    }

    if (!allPassed) {
        OutlinedButton(
            onClick = actions.retryTest,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = GREEN),
        ) { Text("Retry Test") }
    }
}

@Composable
private fun TestCommandRow(result: CommandTestResult) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(CARD, RoundedCornerShape(8.dp))
            .border(1.dp, if (result.passed) GREEN.copy(0.25f) else Color(0xFFFF4D4D).copy(0.25f), RoundedCornerShape(8.dp))
            .padding(10.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Box(
            Modifier.size(22.dp).background(
                if (result.passed) GREEN.copy(0.15f) else Color(0xFFFF4D4D).copy(0.15f), CircleShape
            ),
            contentAlignment = Alignment.Center,
        ) {
            Text(if (result.passed) "✓" else "✗", color = if (result.passed) GREEN else Color(0xFFFF4D4D), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Column(Modifier.weight(1f)) {
            Text("$ ${result.command}", color = Color(0xFF64FFDA), fontFamily = MONO, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            if (result.output.isNotBlank()) {
                Text(result.output.take(100), color = MUTED, fontFamily = MONO, fontSize = 11.sp, lineHeight = 15.sp)
            }
        }
        Text("${result.durationMs}ms", color = Color(0xFF4A5568), fontSize = 9.sp)
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Step 8 — Practice Commands
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun StepPractice(state: TermuxSetupState, actions: TermuxSetupActions) {
    InfoCard(
        title = "Practice Basic Commands",
        body  = "Run each command by tapping the ▶ button. These are the most common Linux commands you'll use throughout the course.",
    )

    PRACTICE_COMMANDS.forEach { cmd ->
        val result = state.practiceResults[cmd.id]
        val isRunning = state.runningCommandId == cmd.id

        PracticeCommandCard(
            cmd = cmd,
            result = result,
            isRunning = isRunning,
            onRun = { actions.runPracticeCommand(cmd) },
        )
    }

    if (state.practiceResults.size >= PRACTICE_COMMANDS.size) {
        SuccessCard(
            title  = "All commands run!",
            detail = "${state.practiceResults.values.count { it.passed }}/${PRACTICE_COMMANDS.size} passed",
            extra  = "Tap Next to complete verification.",
        )
    }
}

@Composable
private fun PracticeCommandCard(
    cmd: PracticeCommand,
    result: CommandTestResult?,
    isRunning: Boolean,
    onRun: () -> Unit,
) {
    val statusColor = when {
        isRunning          -> Color(0xFFFFD700)
        result?.passed == true  -> GREEN
        result?.passed == false -> Color(0xFFFF6B6B)
        else               -> BORDER
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(CARD, RoundedCornerShape(10.dp))
            .border(1.dp, statusColor.copy(0.35f), RoundedCornerShape(10.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Column(Modifier.weight(1f)) {
                Text(cmd.description, color = MUTED, fontSize = 11.sp)
                Text("$ ${cmd.command}", color = Color(0xFF64FFDA), fontFamily = MONO, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
            if (isRunning) {
                CircularProgressIndicator(Modifier.size(22.dp), color = Color(0xFFFFD700), strokeWidth = 2.dp)
            } else if (result?.passed == true) {
                Box(Modifier.size(28.dp).background(GREEN.copy(0.15f), CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Default.Check, null, tint = GREEN, modifier = Modifier.size(14.dp))
                }
            } else {
                IconButton(onClick = onRun, modifier = Modifier.size(32.dp)) {
                    Icon(Icons.Default.PlayArrow, "Run", tint = GREEN)
                }
            }
        }
        if (result != null && result.output.isNotBlank()) {
            Divider(color = BORDER)
            Text(
                result.output.take(200),
                color = if (result.passed) Color(0xFFB0BAC8) else Color(0xFFFF6B6B),
                fontFamily = MONO, fontSize = 11.sp, lineHeight = 15.sp,
            )
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Step 9 — Complete
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun StepComplete(state: TermuxSetupState, onComplete: () -> Unit) {
    val report = state.verificationReport
    val allPassed = state.lessonComplete

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(if (allPassed) "🎉" else "⚠️", fontSize = 64.sp, textAlign = TextAlign.Center)
        Text(
            if (allPassed) "Setup Complete!" else "Almost There…",
            color = if (allPassed) GREEN else Color(0xFFFFD700),
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        Text(
            if (allPassed) "Your Termux SSH environment is fully operational. You can now start any practical lab."
            else "Some checks didn't pass. Go back and complete the missing steps.",
            color = MUTED, fontSize = 13.sp, textAlign = TextAlign.Center,
        )
    }

    // Checklist
    if (report != null) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(CARD, RoundedCornerShape(12.dp))
                .border(1.dp, BORDER, RoundedCornerShape(12.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Verification Checklist", color = GREEN, fontWeight = FontWeight.Bold, fontSize = 13.sp, letterSpacing = 1.sp)
            report.checks.forEach { check ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(20.dp).background(
                            if (check.passed) GREEN.copy(0.15f) else Color(0xFFFF4D4D).copy(0.15f), CircleShape
                        ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(if (check.passed) "✓" else "✗", color = if (check.passed) GREEN else Color(0xFFFF4D4D), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(Modifier.weight(1f)) {
                        Text(check.name, color = if (check.passed) Color.White else MUTED, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text(check.description, color = MUTED, fontSize = 11.sp)
                        if (check.detail.isNotBlank()) Text(check.detail, color = GREEN.copy(0.7f), fontFamily = MONO, fontSize = 10.sp)
                    }
                }
            }
        }
    }

    if (allPassed) {
        Button(
            onClick = onComplete,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            colors = ButtonDefaults.buttonColors(containerColor = GREEN),
            shape = RoundedCornerShape(14.dp),
        ) {
            Text("Start Learning →", color = BG, fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Reusable sub-components
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun StepHeader(step: SetupStep) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Box(
            Modifier.size(48.dp).background(GREEN.copy(0.1f), RoundedCornerShape(14.dp))
                .border(1.5.dp, GREEN.copy(0.3f), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center,
        ) {
            Text(step.emoji, fontSize = 24.sp)
        }
        Column {
            Text("Step ${step.index}", color = GREEN.copy(0.7f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.sp)
            Text(step.title,    color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, lineHeight = 22.sp)
            Text(step.subtitle, color = MUTED,       fontSize = 12.sp)
        }
    }
}

@Composable
private fun InfoCard(title: String, body: String, accent: Color = Color(0xFF4A5568), mono: Boolean = false) {
    Column(
        Modifier.fillMaxWidth().background(CARD, RoundedCornerShape(10.dp))
            .border(1.dp, BORDER, RoundedCornerShape(10.dp)).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(title, color = accent, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
        Text(body,  color = MUTED,  fontSize = 13.sp, lineHeight = 20.sp,
            fontFamily = if (mono) MONO else androidx.compose.ui.text.font.FontFamily.Default)
    }
}

@Composable
private fun WarningCard(message: String) {
    Row(
        Modifier.fillMaxWidth().background(Color(0xFF2B2000), RoundedCornerShape(10.dp))
            .border(1.dp, Color(0xFFFFD700).copy(0.3f), RoundedCornerShape(10.dp)).padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text("⚠", fontSize = 16.sp)
        Text(message, color = Color(0xFFFFD700), fontSize = 12.sp, lineHeight = 18.sp)
    }
}

@Composable
private fun SuccessCard(title: String, detail: String, extra: String = "") {
    Column(
        Modifier.fillMaxWidth().background(Color(0xFF0A2A1A), RoundedCornerShape(10.dp))
            .border(1.dp, GREEN.copy(0.4f), RoundedCornerShape(10.dp)).padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(22.dp).background(GREEN.copy(0.15f), CircleShape), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Check, null, tint = GREEN, modifier = Modifier.size(14.dp))
            }
            Text(title, color = GREEN, fontWeight = FontWeight.Bold, fontSize = 15.sp)
        }
        if (detail.isNotBlank()) Text(detail, color = GREEN.copy(0.7f), fontFamily = MONO, fontSize = 12.sp)
        if (extra.isNotBlank())  Text(extra,  color = MUTED, fontSize = 12.sp)
    }
}

@Composable
private fun CodeBlock(code: String, copyable: Boolean = false) {
    var copied by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0D1117), RoundedCornerShape(8.dp))
            .border(1.dp, Color(0xFF2D4A2D), RoundedCornerShape(8.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = "$ $code",
            color = GREEN,
            fontFamily = MONO,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.weight(1f),
        )
        if (copyable) {
            Text(
                text = if (copied) "✓" else "copy",
                color = if (copied) GREEN else MUTED,
                fontSize = 10.sp,
                modifier = Modifier.clickable { copied = true },
            )
        }
    }
}

@Composable
private fun ExpectedOutputCard(label: String, expected: String, sample: String) {
    Column(
        Modifier.fillMaxWidth().background(Color(0xFF0D1B2E), RoundedCornerShape(8.dp))
            .border(1.dp, Color(0xFF233554), RoundedCornerShape(8.dp)).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(label, color = Color(0xFF4A90D9), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        Text(expected, color = MUTED, fontSize = 12.sp, lineHeight = 17.sp)
        if (sample.isNotBlank()) {
            Spacer(Modifier.height(2.dp))
            Text(sample, color = Color(0xFFB0BAC8), fontFamily = MONO, fontSize = 11.sp,
                modifier = Modifier.fillMaxWidth().background(Color(0xFF0A0E1A), RoundedCornerShape(4.dp)).padding(6.dp))
        }
    }
}

@Composable
private fun InstallSteps(steps: List<String>) {
    Column(
        Modifier.fillMaxWidth().background(CARD, RoundedCornerShape(8.dp))
            .border(1.dp, BORDER, RoundedCornerShape(8.dp)).padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        steps.forEach { step ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("›", color = GREEN, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Text(step, color = MUTED, fontSize = 13.sp, lineHeight = 18.sp)
            }
        }
    }
}

@Composable
private fun SectionLabel(text: String) {
    Text(text, color = MUTED, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 0.5.sp)
}

@Composable
private fun SetupField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String = "",
    isPassword: Boolean = false,
    keyboard: KeyboardType = KeyboardType.Text,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(label, color = MUTED, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
        OutlinedTextField(
            value = value, onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text(placeholder, color = Color(0xFF2D3748), fontSize = 13.sp) },
            visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(keyboardType = keyboard),
            singleLine = true,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = GREEN, unfocusedBorderColor = BORDER,
                focusedTextColor = Color.White, unfocusedTextColor = Color(0xFFCDD6F4),
                cursorColor = GREEN, focusedContainerColor = Color(0xFF0D1B2E),
                unfocusedContainerColor = Color(0xFF0D1B2E),
            ),
            shape = RoundedCornerShape(8.dp),
        )
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// Bottom navigation bar
// ─────────────────────────────────────────────────────────────────────────────

@Composable
private fun BottomNavBar(
    step: SetupStep,
    canAdvance: Boolean,
    isConnecting: Boolean,
    isLessonComplete: Boolean,
    onBack: () -> Unit,
    onNext: () -> Unit,
    onComplete: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0D1117))
            .border(1.dp, BORDER)
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (!step.isFirst) {
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = MUTED),
                border = ButtonDefaults.outlinedButtonBorder.copy(
                    brush = androidx.compose.ui.graphics.SolidColor(BORDER)
                ),
            ) { Text("← Back") }
        } else {
            Spacer(Modifier.weight(1f))
        }

        if (step == SetupStep.COMPLETE) {
            if (isLessonComplete) {
                Button(
                    onClick = onComplete, modifier = Modifier.weight(2f),
                    colors = ButtonDefaults.buttonColors(containerColor = GREEN),
                ) { Text("Start Learning →", color = BG, fontWeight = FontWeight.Bold) }
            }
        } else {
            Button(
                onClick = onNext,
                modifier = Modifier.weight(if (step.isFirst) 2f else 1f),
                enabled = canAdvance && !isConnecting,
                colors = ButtonDefaults.buttonColors(
                    containerColor = GREEN, disabledContainerColor = Color(0xFF1A2A1A),
                ),
            ) {
                Text(
                    if (step == SetupStep.PRACTICE) "Next → Verify" else "Next →",
                    color = if (canAdvance) BG else MUTED,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────────────────────
// canAdvance logic
// ─────────────────────────────────────────────────────────────────────────────

private fun canAdvance(state: TermuxSetupState, connState: GlobalConnectionState): Boolean =
    when (state.currentStep) {
        SetupStep.INSTALL_TERMUX,
        SetupStep.INSTALL_OPENSSH,
        SetupStep.CONFIGURE_SSH,
        SetupStep.START_SERVER,
        SetupStep.FIND_DETAILS  -> true   // instructional — always allow next
        SetupStep.CONNECT       -> connState.status is com.ethicalhacking.core.terminal.ConnectionStatus.Connected
        SetupStep.TEST          -> state.testReport?.allPassed == true
        SetupStep.PRACTICE      -> state.practiceResults.size >= PRACTICE_COMMANDS.size
        SetupStep.COMPLETE      -> false  // uses "Start Learning" button directly
    }
