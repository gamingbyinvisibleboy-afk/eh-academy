package com.ethicalhacking.feature.lesson.ui.blocks.read

import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import com.ethicalhacking.feature.lesson.engine.LessonBlock
import com.ethicalhacking.feature.lesson.ui.BgCode
import com.ethicalhacking.feature.lesson.ui.BorderDim
import com.ethicalhacking.feature.lesson.ui.blocks.shared.CodeLine
import com.ethicalhacking.feature.lesson.ui.blocks.shared.InfoCard
import com.ethicalhacking.feature.lesson.ui.blocks.shared.LabelText

@Composable
internal fun ExampleBlockRenderer(block: LessonBlock.Example) {
    InfoCard(bg = BgCode) {
        LabelText(block.label.uppercase())
        CodeLine(block.code)
        if (block.output != null) {
            HorizontalDivider(color = BorderDim)
            LabelText("OUTPUT")
            Text(block.output, color = Color(0xFFB0C4D8), fontSize = 13.sp,
                fontFamily = FontFamily.Monospace, lineHeight = 19.sp)
        }
    }
}
