package com.ethicalhacking.feature.terminal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethicalhacking.core.terminal.OutputType
import com.ethicalhacking.core.terminal.TerminalOutput
import kotlinx.coroutines.launch

@Composable
fun TerminalOutputViewer(
    lines: List<TerminalOutput>,
    modifier: Modifier = Modifier,
    minHeight: Dp = 180.dp,
    maxHeight: Dp = 320.dp,
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    // Auto-scroll to bottom when new lines arrive
    LaunchedEffect(lines.size) {
        if (lines.isNotEmpty()) {
            scope.launch { listState.animateScrollToItem(lines.size - 1) }
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = minHeight, max = maxHeight)
            .background(Color(0xFF0D1117), RoundedCornerShape(8.dp))
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(1.dp),
    ) {
        items(lines, key = { "${it.timestampMs}_${it.text.hashCode()}" }) { line ->
            TerminalLine(line)
        }
    }
}

@Composable
private fun TerminalLine(line: TerminalOutput) {
    val color = when (line.type) {
        OutputType.COMMAND -> Color(0xFF64FFDA)   // cyan — "$ cmd"
        OutputType.STDOUT  -> Color(0xFFE2E8F0)   // light white
        OutputType.STDERR  -> Color(0xFFFC8181)   // red
        OutputType.ERROR   -> Color(0xFFFF4D4D)   // bright red
        OutputType.SYSTEM  -> Color(0xFF718096)   // gray
    }
    val weight = if (line.type == OutputType.COMMAND) FontWeight.Bold else FontWeight.Normal

    Text(
        text = line.text,
        color = color,
        fontSize = 12.sp,
        fontFamily = FontFamily.Monospace,
        fontWeight = weight,
        lineHeight = 16.sp,
    )
}
