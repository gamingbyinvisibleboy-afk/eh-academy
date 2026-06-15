package com.ethicalhacking.feature.lesson

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethicalhacking.feature.terminal.TerminalPanel

/**
 * Embeds a lesson command code block with a "Run" button.
 * When the user taps Run, the command is passed to TerminalPanel via
 * prefilledCommand, which auto-executes it.
 */
@Composable
fun LessonCommandBlock(
    command: LessonCommand,
    status: LessonCommandStatus = LessonCommandStatus.PENDING,
    accentColor: Color = Color(0xFF00FF88),
    onRun: (String) -> Unit,
) {
    val statusColor = when (status) {
        LessonCommandStatus.PASSED -> Color(0xFF00FF88)
        LessonCommandStatus.FAILED -> Color(0xFFFF6B6B)
        LessonCommandStatus.RUNNING -> Color(0xFFFFD700)
        LessonCommandStatus.PENDING -> Color(0xFF4A5568)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0D1117), RoundedCornerShape(10.dp))
            .border(1.dp, statusColor.copy(0.4f), RoundedCornerShape(10.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (command.description.isNotBlank()) {
            Text(command.description, color = Color(0xFF8892B0), fontSize = 12.sp)
        }

        Row(
            Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = "$ ${command.command}",
                color = accentColor,
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.weight(1f),
            )
            if (status == LessonCommandStatus.RUNNING) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    color = Color(0xFFFFD700),
                    strokeWidth = 2.dp,
                )
            } else {
                IconButton(
                    onClick = { onRun(command.command) },
                    modifier = Modifier.size(32.dp),
                ) {
                    Icon(Icons.Default.PlayArrow, "Run", tint = accentColor)
                }
            }
        }

        if (status == LessonCommandStatus.PASSED) {
            Text("✓ Passed", color = Color(0xFF00FF88), fontSize = 11.sp)
        } else if (status == LessonCommandStatus.FAILED) {
            Text("✗ Check output and try again", color = Color(0xFFFF6B6B), fontSize = 11.sp)
        }
    }
}

/**
 * The lesson terminal bridge composable — shows a TerminalPanel below lesson content.
 * [prefilledCommand] is set when the user taps "Run" on a LessonCommandBlock.
 */
@Composable
fun LessonTerminalBridge(
    lessonId: String,
    accentColor: Color = Color(0xFF00FF88),
    modifier: Modifier = Modifier,
) {
    var prefilledCommand by remember { mutableStateOf<String?>(null) }

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        TerminalPanel(
            accentColor = accentColor,
            prefilledCommand = prefilledCommand,
            modifier = Modifier.fillMaxWidth().heightIn(min = 200.dp, max = 350.dp),
        )
    }
}
