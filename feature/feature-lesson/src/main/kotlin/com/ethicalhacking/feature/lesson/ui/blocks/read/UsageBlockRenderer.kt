package com.ethicalhacking.feature.lesson.ui.blocks.read

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.sp
import com.ethicalhacking.feature.lesson.engine.LessonBlock
import com.ethicalhacking.feature.lesson.ui.TextBody
import com.ethicalhacking.feature.lesson.ui.blocks.shared.CodeBox
import com.ethicalhacking.feature.lesson.ui.blocks.shared.InfoCard
import com.ethicalhacking.feature.lesson.ui.blocks.shared.LabelText

@Composable
internal fun UsageBlockRenderer(block: LessonBlock.Usage) {
    InfoCard {
        LabelText("USAGE")
        Text(block.description, color = TextBody, fontSize = 14.sp, lineHeight = 21.sp)
        CodeBox(block.syntax)
    }
}
