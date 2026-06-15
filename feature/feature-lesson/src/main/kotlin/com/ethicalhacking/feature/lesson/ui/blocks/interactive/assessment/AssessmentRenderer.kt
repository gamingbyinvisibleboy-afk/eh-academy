package com.ethicalhacking.feature.lesson.ui.blocks.interactive.assessment

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.ethicalhacking.feature.lesson.engine.LessonBlock
import com.ethicalhacking.feature.lesson.ui.TextMuted
import com.ethicalhacking.feature.lesson.ui.TextWhite
import com.ethicalhacking.feature.lesson.ui.blocks.shared.InfoCard
import com.ethicalhacking.feature.lesson.ui.blocks.shared.LabelText

@Composable
internal fun AssessmentRenderer(block: LessonBlock.Assessment) {
    InfoCard(bg = Color(0xFF080310), border = Color(0xFF7C4DFF).copy(0.3f)) {
        LabelText("ASSESSMENT", color = Color(0xFF7C4DFF))
        Text(block.title, color = TextWhite, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        Text("${block.questions.size} questions · Pass mark: ${(block.passMark * 100).toInt()}%",
            color = TextMuted, fontSize = 12.sp)
    }
}
