package com.ethicalhacking.feature.lesson.ui.blocks.interactive.commandinput

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethicalhacking.feature.lesson.engine.BlockPhase
import com.ethicalhacking.feature.lesson.engine.LessonBlock
import com.ethicalhacking.feature.lesson.engine.LessonEngineUiState
import com.ethicalhacking.feature.lesson.ui.*
import com.ethicalhacking.feature.lesson.ui.blocks.shared.LabelText

/**
 * Renders a CommandInput block in one of three visual modes:
 *
 *   SINGLE_LINE — one-line $ prompt (existing behaviour, default)
 *   MULTI_LINE  — taller BasicTextField for sequences of commands
 *   SCRIPT      — full-height script editor aesthetic (monospace, line-numbered feel)
 *
 * The prompt text, connection state, and result panel are shared across all modes.
 */
@Composable
internal fun CommandInputRenderer(
    block: LessonBlock.CommandInput,
    uiState: LessonEngineUiState,
    focusRequester: FocusRequester,
    isConnected: Boolean,
    onUpdateInput: (String) -> Unit,
    onRun: (String) -> Unit,
) {
    val isActive  = uiState.activeBlockId == block.id
    val isRunning = isActive && uiState.phase is BlockPhase.Running
    val result    = uiState.blockResults[block.id]

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            LabelText("YOUR TASK", color = Color(0xFF64B5F6))
            Text(block.prompt, color = TextWhite, fontSize = 17.sp,
                fontWeight = FontWeight.Medium, lineHeight = 25.sp)
        }

        if (isActive && result == null) {
            when (block.mode) {
                LessonBlock.CommandInputMode.SINGLE_LINE -> SingleLineInput(
                    uiState, block, focusRequester, isConnected, isRunning, onUpdateInput, onRun,
                )
                LessonBlock.CommandInputMode.MULTI_LINE  -> MultiLineInput(
                    uiState, block, focusRequester, isConnected, isRunning, onUpdateInput,
                )
                LessonBlock.CommandInputMode.SCRIPT      -> ScriptInput(
                    uiState, block, focusRequester, isConnected, isRunning, onUpdateInput,
                )
            }

            if (!isConnected) {
                Row(
                    modifier = Modifier.fillMaxWidth()
                        .background(Color(0xFF1A0D00), RoundedCornerShape(8.dp))
                        .border(1.dp, Color(0xFFFFD700).copy(0.35f), RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Default.Warning, null, tint = Color(0xFFFFD700), modifier = Modifier.size(14.dp))
                    Text("Tap the SSH chip in the top bar to connect",
                        color = Color(0xFFFFD700), fontSize = 12.sp)
                }
            }
        }

        if (result != null) {
            Column(
                modifier = Modifier.fillMaxWidth()
                    .background(BgCard, RoundedCornerShape(12.dp))
                    .border(1.dp, BorderDim, RoundedCornerShape(12.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                LabelText("YOU TYPED")
                Text("$ ${result.input}",
                    modifier = Modifier.fillMaxWidth().background(BgCode, RoundedCornerShape(6.dp)).padding(10.dp),
                    color = Accent, fontSize = 14.sp, fontFamily = FontFamily.Monospace)
                LabelText("OUTPUT")
                Text(result.output,
                    modifier = Modifier.fillMaxWidth().background(BgCode, RoundedCornerShape(6.dp)).padding(10.dp),
                    color = Color(0xFFB0C4D8), fontSize = 13.sp,
                    fontFamily = FontFamily.Monospace, lineHeight = 20.sp)
            }
        }
    }
}

@Composable
private fun SingleLineInput(
    uiState: LessonEngineUiState,
    block: LessonBlock.CommandInput,
    focusRequester: FocusRequester,
    isConnected: Boolean,
    isRunning: Boolean,
    onUpdateInput: (String) -> Unit,
    onRun: (String) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(BgCard, RoundedCornerShape(14.dp))
            .border(2.dp, if (isConnected) Accent.copy(0.5f) else BorderDim, RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp, vertical = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text("$", color = if (isConnected) Accent else TextMuted,
            fontSize = 20.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
        BasicTextField(
            value = uiState.inputText,
            onValueChange = onUpdateInput,
            modifier = Modifier.weight(1f).focusRequester(focusRequester),
            textStyle = TextStyle(color = TextWhite, fontSize = 19.sp, fontFamily = FontFamily.Monospace),
            cursorBrush = SolidColor(Accent),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Go),
            keyboardActions  = KeyboardActions(onGo = { onRun(uiState.inputText.trim()) }),
            singleLine = true,
            enabled = isConnected && !isRunning,
            decorationBox = { inner ->
                if (uiState.inputText.isEmpty()) {
                    Text(
                        if (isConnected) "type command here…" else "connect SSH to practice",
                        color = TextMuted.copy(0.45f), fontSize = 19.sp, fontFamily = FontFamily.Monospace,
                    )
                }
                inner()
            },
        )
        if (isRunning) {
            CircularProgressIndicator(color = Accent, modifier = Modifier.size(22.dp), strokeWidth = 2.5.dp)
        }
    }
}

@Composable
private fun MultiLineInput(
    uiState: LessonEngineUiState,
    block: LessonBlock.CommandInput,
    focusRequester: FocusRequester,
    isConnected: Boolean,
    isRunning: Boolean,
    onUpdateInput: (String) -> Unit,
) {
    val minHeight = (block.expectedLines.coerceAtLeast(2) * 28).dp
    BasicTextField(
        value = uiState.inputText,
        onValueChange = onUpdateInput,
        modifier = Modifier
            .fillMaxWidth()
            .focusRequester(focusRequester)
            .background(BgCard, RoundedCornerShape(12.dp))
            .border(2.dp, if (isConnected) Accent.copy(0.5f) else BorderDim, RoundedCornerShape(12.dp))
            .padding(14.dp)
            .heightIn(min = minHeight),
        textStyle = TextStyle(color = TextWhite, fontSize = 16.sp, fontFamily = FontFamily.Monospace, lineHeight = 26.sp),
        cursorBrush = SolidColor(Accent),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
        enabled = isConnected && !isRunning,
        decorationBox = { inner ->
            if (uiState.inputText.isEmpty()) {
                Text("type commands, one per line…",
                    color = TextMuted.copy(0.45f), fontSize = 16.sp, fontFamily = FontFamily.Monospace)
            }
            inner()
        },
    )
}

@Composable
private fun ScriptInput(
    uiState: LessonEngineUiState,
    block: LessonBlock.CommandInput,
    focusRequester: FocusRequester,
    isConnected: Boolean,
    isRunning: Boolean,
    onUpdateInput: (String) -> Unit,
) {
    val minHeight = (block.expectedLines.coerceAtLeast(6) * 24).dp
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF070D1A), RoundedCornerShape(12.dp))
            .border(2.dp, if (isConnected) Color(0xFF3A5A8A) else BorderDim, RoundedCornerShape(12.dp)),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF0D1A2E), RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
                .padding(horizontal = 14.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            listOf(Color(0xFFFF5F56), Color(0xFFFFBD2E), Color(0xFF27C93F))
                .forEach { dot -> Box(Modifier.size(10.dp).background(dot, androidx.compose.foundation.shape.CircleShape)) }
            Spacer(Modifier.weight(1f))
            Text("bash", color = TextMuted, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
        }
        BasicTextField(
            value = uiState.inputText,
            onValueChange = onUpdateInput,
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester)
                .padding(14.dp)
                .heightIn(min = minHeight),
            textStyle = TextStyle(color = Color(0xFFCDD6F4), fontSize = 15.sp,
                fontFamily = FontFamily.Monospace, lineHeight = 24.sp),
            cursorBrush = SolidColor(Accent),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
            enabled = isConnected && !isRunning,
            decorationBox = { inner ->
                if (uiState.inputText.isEmpty()) {
                    Text("#!/bin/bash\n# write your script here…",
                        color = TextMuted.copy(0.35f), fontSize = 15.sp, fontFamily = FontFamily.Monospace)
                }
                inner()
            },
        )
    }
}
