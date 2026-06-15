package com.ethicalhacking.feature.lesson.ui.blocks.read

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.ethicalhacking.feature.lesson.engine.LessonBlock
import com.ethicalhacking.feature.lesson.ui.TextBody
import com.ethicalhacking.feature.lesson.ui.TextWhite
import com.ethicalhacking.feature.lesson.ui.blocks.shared.InfoCard
import com.ethicalhacking.feature.lesson.ui.blocks.shared.LabelText

@Composable
internal fun TheoryBlockRenderer(block: LessonBlock.Theory) {
    InfoCard {
        LabelText("THEORY")
        Text(block.title, color = TextWhite, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Text(block.body, color = TextBody, fontSize = 14.sp, lineHeight = 22.sp)
    }
}
