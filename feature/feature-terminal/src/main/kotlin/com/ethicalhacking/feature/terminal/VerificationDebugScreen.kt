package com.ethicalhacking.feature.terminal

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.ethicalhacking.core.terminal.ConnectionVerificationEngine
import com.ethicalhacking.core.terminal.GlobalConnectionState
import com.ethicalhacking.core.ui.semantics.stableId
import com.ethicalhacking.core.terminal.VerificationCheck
import com.ethicalhacking.core.terminal.VerificationReport

/**
 * Shows the ConnectionVerificationEngine state — all 4 milestone checks,
 * the current VerificationReport, and controls to re-run or reset.
 * Used to debug lesson completion logic in the Termux Setup Lesson.
 */
@Composable
fun VerificationDebugScreen(
    onBack: () -> Unit,
    vm: DebugInfoViewModel = hiltViewModel(),
) {
    val connState by vm.connectionState.collectAsState()
    val verState by vm.verificationState.collectAsState()
    VerificationDebugScreenContent(
        connState = connState,
        verState = verState,
        onBack = onBack,
        onRunVerification = vm::runVerification,
        onResetVerification = vm::resetVerification,
    )
}

/**
 * Stateless content (Playbook C) so portal capture can render the real screen.
 * Tagged "SCREEN.VERIFICATION_DEBUG".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VerificationDebugScreenContent(
    connState: GlobalConnectionState,
    verState: ConnectionVerificationEngine.VerificationState,
    onBack: () -> Unit,
    onRunVerification: () -> VerificationReport,
    onResetVerification: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = Color(0xFF00FF88)
    var report by remember { mutableStateOf<VerificationReport?>(null) }

    Scaffold(
        modifier = modifier.stableId("SCREEN.VERIFICATION_DEBUG"),
        topBar = {
            TopAppBar(
                title = { Text("Verification Debug", color = accent, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = accent) }
                },
                actions = {
                    IconButton(onClick = { report = onRunVerification() }) {
                        Icon(Icons.Default.Refresh, null, tint = accent)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color(0xFF0A0E1A)),
            )
        },
        containerColor = Color(0xFF0A0E1A),
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // ── Engine milestone state ────────────────────────────────────
            DebugSectionCard("Verification Milestones", Color(0xFF4A90D9)) {
                Text(
                    "Live state of the ConnectionVerificationEngine — updated as the Termux Setup Lesson runs.",
                    color = Color(0xFF8892B0), fontSize = 11.sp,
                )
                MilestoneRow("SSH Connected",          connState.status is com.ethicalhacking.core.terminal.ConnectionStatus.Connected)
                MilestoneRow("Test Commands Passed",   verState.testCommandsPassed)
                MilestoneRow("Folder Created",         verState.folderCreated)
                MilestoneRow("Directory Changed",      verState.directoryChanged)
                if (verState.whoamiOutput.isNotBlank()) {
                    DebugKV("whoami output", verState.whoamiOutput, valueFont = FontFamily.Monospace)
                }
                if (verState.ipAddress.isNotBlank()) {
                    DebugKV("IP address",   verState.ipAddress, valueFont = FontFamily.Monospace)
                }
            }

            // ── Verification report ─────────────────────────────────────
            DebugSectionCard("Verification Report", Color(0xFFFF9800)) {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Button(
                        onClick = { report = onRunVerification() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9800)),
                        shape = RoundedCornerShape(8.dp),
                    ) { Text("Run Verification", color = Color(0xFF0A0E1A), fontWeight = FontWeight.Bold) }

                    OutlinedButton(
                        onClick = { onResetVerification(); report = null },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFFF6B6B)),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF3A1A1A)),
                        shape = RoundedCornerShape(8.dp),
                    ) { Text("Reset") }
                }

                val r = report
                if (r == null) {
                    Text("Tap 'Run Verification' or use the refresh icon", color = Color(0xFF4A5568), fontSize = 12.sp)
                } else {
                    Spacer(Modifier.height(4.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            if (r.allPassed) "ALL PASSED ✓" else "CHECKS FAILED",
                            color = if (r.allPassed) Color(0xFF00E676) else Color(0xFFFF6B6B),
                            fontWeight = FontWeight.Bold, fontSize = 14.sp,
                        )
                        Text("${r.passCount}/${r.totalCount} · ${r.percentage}%",
                            color = Color(0xFF8892B0), fontSize = 12.sp)
                    }

                    LinearProgressIndicator(
                        progress = { r.percentage / 100f },
                        modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                        color = if (r.allPassed) Color(0xFF00E676) else Color(0xFFFF9800),
                        trackColor = Color(0xFF1E2A3A),
                    )

                    r.checks.forEach { check ->
                        CheckRow(check)
                    }
                }
            }

            // ── Current lesson ID guidance ────────────────────────────────
            DebugSectionCard("How to Use", Color(0xFF00FF88)) {
                val items = listOf(
                    "Connect SSH → Milestone 1 turns green",
                    "Complete Termux Setup Step 7 (Test) → Milestone 2 green",
                    "Run 'mkdir test_folder' in Setup Step 8 → Milestone 3 green",
                    "Run 'cd test_folder && pwd' → Milestone 4 green",
                    "Tap 'Run Verification' → see full report",
                    "'Reset' clears all milestones for a fresh test",
                )
                items.forEach { text ->
                    Row(Modifier.padding(start = 4.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("›", color = Color(0xFF00FF88), fontSize = 11.sp)
                        Text(text, color = Color(0xFF8892B0), fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
private fun MilestoneRow(label: String, passed: Boolean) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(
                if (passed) Color(0xFF0A1F12) else Color(0xFF0D0D0D),
                RoundedCornerShape(6.dp),
            )
            .border(
                1.dp,
                if (passed) Color(0xFF00E676).copy(0.3f) else Color(0xFF1E2A3A),
                RoundedCornerShape(6.dp),
            )
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Box(
            Modifier
                .size(20.dp)
                .background(
                    if (passed) Color(0xFF00E676) else Color(0xFF1E2A3A),
                    CircleShape,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (passed)
                Icon(Icons.Default.Check, null, tint = Color(0xFF0A0E1A), modifier = Modifier.size(12.dp))
            else
                Icon(Icons.Default.Close, null, tint = Color(0xFF4A5568), modifier = Modifier.size(10.dp))
        }
        Text(
            label,
            color = if (passed) Color(0xFF00E676) else Color(0xFF8892B0),
            fontSize = 12.sp,
            fontWeight = if (passed) FontWeight.SemiBold else FontWeight.Normal,
        )
    }
}

@Composable
private fun CheckRow(check: VerificationCheck) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(
                if (check.passed) Color(0xFF0A1F12) else Color(0xFF1A0A0A),
                RoundedCornerShape(8.dp),
            )
            .border(
                1.dp,
                if (check.passed) Color(0xFF00E676).copy(0.25f) else Color(0xFFFF6B6B).copy(0.25f),
                RoundedCornerShape(8.dp),
            )
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                if (check.passed) Icons.Default.Check else Icons.Default.Close,
                null,
                tint = if (check.passed) Color(0xFF00E676) else Color(0xFFFF6B6B),
                modifier = Modifier.size(14.dp),
            )
            Text(
                check.name,
                color = if (check.passed) Color(0xFF00E676) else Color(0xFFFF6B6B),
                fontWeight = FontWeight.SemiBold, fontSize = 12.sp,
            )
        }
        Text(check.description, color = Color(0xFF8892B0), fontSize = 10.sp)
        if (check.detail.isNotBlank()) {
            Text(check.detail, color = Color(0xFF4A90D9), fontSize = 10.sp, fontFamily = FontFamily.Monospace)
        }
    }
}
