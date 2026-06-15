package com.ethicalhacking.feature.terminal

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel

// TerminalPanel is the embeddable terminal widget used inside lesson screens.
// Drop it anywhere in a Compose layout — it manages its own SSH session.
@Composable
fun TerminalPanel(
    accentColor: Color = Color(0xFF00FF88),
    prefilledCommand: String? = null,
    modifier: Modifier = Modifier,
    vm: TerminalViewModel = hiltViewModel(),
) {
    val state by vm.state.collectAsState()

    // Auto-run a prefilled command when it changes (e.g. lesson tapped "Run ls -la")
    LaunchedEffect(prefilledCommand) {
        if (!prefilledCommand.isNullOrBlank()) {
            vm.runLessonCommand(prefilledCommand)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF0A0E1A), RoundedCornerShape(12.dp))
            .border(1.dp, Color(0xFF233554), RoundedCornerShape(12.dp))
            .padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        // Header row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "TERMINAL",
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                color = accentColor,
            )
            TerminalConnectionStatus(status = state.connectionStatus)
        }

        // Output viewer
        TerminalOutputViewer(
            lines = state.outputLines,
        )

        // Input toolbar
        TerminalToolbar(
            input = state.currentInput,
            onInputChange = { vm.updateInput(it) },
            onRun = { vm.runCommand(state.currentInput) },
            onClear = { vm.clearOutput() },
            isRunning = state.isExecuting,
            accentColor = accentColor,
        )
    }
}
