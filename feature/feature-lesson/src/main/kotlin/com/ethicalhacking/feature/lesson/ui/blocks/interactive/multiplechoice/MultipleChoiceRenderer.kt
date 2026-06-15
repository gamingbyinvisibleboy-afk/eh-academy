package com.ethicalhacking.feature.lesson.ui.blocks.interactive.multiplechoice

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethicalhacking.feature.lesson.engine.LessonBlock
import com.ethicalhacking.feature.lesson.engine.LessonEngineUiState
import com.ethicalhacking.feature.lesson.ui.*
import com.ethicalhacking.feature.lesson.ui.blocks.shared.LabelText

@Composable
internal fun MultipleChoiceRenderer(
    block: LessonBlock.MultipleChoice,
    uiState: LessonEngineUiState,
    onSelectChoice: (Int) -> Unit,
) {
    val result = uiState.blockResults[block.id]

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        LabelText("QUESTION", color = Color(0xFF64B5F6))
        Text(block.question, color = TextWhite, fontSize = 17.sp,
            fontWeight = FontWeight.Medium, lineHeight = 25.sp)

        block.options.forEachIndexed { idx, option ->
            val isSelected = uiState.selectedChoice == idx
            val answered   = result != null
            val isCorrect  = idx == block.correctIndex

            val borderColor = when {
                answered && isCorrect                -> ColorOk
                answered && isSelected && !isCorrect -> ColorFail
                isSelected                           -> Accent.copy(0.6f)
                else                                 -> BorderDim
            }
            val bgColor = when {
                answered && isCorrect                -> Color(0xFF071A0D)
                answered && isSelected && !isCorrect -> Color(0xFF160306)
                isSelected                           -> Accent.copy(0.08f)
                else                                 -> BgCard
            }

            Row(
                modifier = Modifier.fillMaxWidth()
                    .background(bgColor, RoundedCornerShape(10.dp))
                    .border(1.5.dp, borderColor, RoundedCornerShape(10.dp))
                    .then(if (!answered) Modifier.clickable { onSelectChoice(idx) } else Modifier)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier.size(22.dp)
                        .background(borderColor.copy(0.15f), CircleShape)
                        .border(1.5.dp, borderColor, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(('A' + idx).toString(), color = borderColor,
                        fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Text(option, color = TextWhite, fontSize = 15.sp, modifier = Modifier.weight(1f))
                if (answered && isCorrect)
                    Icon(Icons.Default.CheckCircle, null, tint = ColorOk, modifier = Modifier.size(18.dp))
                if (answered && isSelected && !isCorrect)
                    Icon(Icons.Default.Cancel, null, tint = ColorFail, modifier = Modifier.size(18.dp))
            }
        }

        if (result != null && block.explanation.isNotBlank()) {
            Text(block.explanation, color = TextMuted, fontSize = 13.sp,
                lineHeight = 20.sp, fontStyle = FontStyle.Italic)
        }
    }
}
