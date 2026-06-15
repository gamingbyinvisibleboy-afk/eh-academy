package com.ethicalhacking.feature.lesson.ui.blocks.interactive.textquestion

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethicalhacking.feature.lesson.engine.LessonBlock
import com.ethicalhacking.feature.lesson.engine.LessonEngineUiState
import com.ethicalhacking.feature.lesson.ui.*
import com.ethicalhacking.feature.lesson.ui.blocks.shared.LabelText

@Composable
internal fun TextQuestionRenderer(
    block: LessonBlock.TextQuestion,
    uiState: LessonEngineUiState,
    onUpdateInput: (String) -> Unit,
    focusRequester: FocusRequester,
) {
    val isActive = uiState.activeBlockId == block.id
    val result   = uiState.blockResults[block.id]

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        LabelText("QUESTION", color = androidx.compose.ui.graphics.Color(0xFF64B5F6))
        Text(block.question, color = TextWhite, fontSize = 17.sp,
            fontWeight = FontWeight.Medium, lineHeight = 25.sp)

        if (isActive && result == null) {
            BasicTextField(
                value = uiState.inputText,
                onValueChange = onUpdateInput,
                modifier = Modifier.fillMaxWidth().focusRequester(focusRequester)
                    .background(BgCard, RoundedCornerShape(12.dp))
                    .border(2.dp, Accent.copy(0.4f), RoundedCornerShape(12.dp))
                    .padding(14.dp),
                textStyle = TextStyle(color = TextWhite, fontSize = 17.sp),
                cursorBrush = SolidColor(Accent),
                singleLine = true,
                decorationBox = { inner ->
                    if (uiState.inputText.isEmpty())
                        Text("type your answer…", color = TextMuted.copy(0.5f), fontSize = 17.sp)
                    inner()
                },
            )
        }
        if (result != null) {
            Text("Your answer: ${result.input}",
                color = if (result.isCorrect) ColorOk else ColorFail,
                fontSize = 14.sp, fontWeight = FontWeight.Medium)
        }
    }
}
