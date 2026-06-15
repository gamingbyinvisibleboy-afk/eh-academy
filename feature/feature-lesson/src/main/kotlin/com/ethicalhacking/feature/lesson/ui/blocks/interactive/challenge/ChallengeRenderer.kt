package com.ethicalhacking.feature.lesson.ui.blocks.interactive.challenge

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.ethicalhacking.feature.lesson.engine.LessonBlock
import com.ethicalhacking.feature.lesson.ui.TextWhite
import com.ethicalhacking.feature.lesson.ui.blocks.shared.InfoCard
import com.ethicalhacking.feature.lesson.ui.blocks.shared.LabelText

@Composable
internal fun ChallengeRenderer(block: LessonBlock.Challenge) {
    InfoCard(bg = Color(0xFF0D0700), border = Color(0xFFFF6B35).copy(0.3f)) {
        LabelText("CHALLENGE", color = Color(0xFFFF6B35))
        Text(block.description, color = TextWhite, fontSize = 16.sp,
            fontWeight = FontWeight.Medium, lineHeight = 24.sp)
    }
}
