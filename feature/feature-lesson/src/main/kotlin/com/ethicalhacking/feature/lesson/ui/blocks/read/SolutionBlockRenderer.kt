package com.ethicalhacking.feature.lesson.ui.blocks.read

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import com.ethicalhacking.feature.lesson.engine.LessonBlock
import com.ethicalhacking.feature.lesson.ui.Accent
import com.ethicalhacking.feature.lesson.ui.TextBody
import com.ethicalhacking.feature.lesson.ui.blocks.shared.CodeLine
import com.ethicalhacking.feature.lesson.ui.blocks.shared.InfoCard
import com.ethicalhacking.feature.lesson.ui.blocks.shared.LabelText

@Composable
internal fun SolutionBlockRenderer(block: LessonBlock.Solution) {
    InfoCard(bg = Color(0xFF080310), border = Color(0xFF7C4DFF).copy(0.3f)) {
        LabelText("SOLUTION", color = Color(0xFF7C4DFF))
        CodeLine(block.command, color = Accent)
        Text(block.explanation, color = TextBody, fontSize = 13.sp, lineHeight = 20.sp)
    }
}
