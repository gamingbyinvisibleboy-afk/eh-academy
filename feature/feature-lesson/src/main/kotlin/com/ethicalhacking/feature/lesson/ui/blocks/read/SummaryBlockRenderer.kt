package com.ethicalhacking.feature.lesson.ui.blocks.read

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethicalhacking.feature.lesson.engine.LessonBlock
import com.ethicalhacking.feature.lesson.ui.Accent
import com.ethicalhacking.feature.lesson.ui.TextBody
import com.ethicalhacking.feature.lesson.ui.blocks.shared.InfoCard
import com.ethicalhacking.feature.lesson.ui.blocks.shared.LabelText

@Composable
internal fun SummaryBlockRenderer(block: LessonBlock.Summary) {
    InfoCard(bg = androidx.compose.ui.graphics.Color(0xFF050F08), border = Accent.copy(0.2f)) {
        LabelText(block.heading.uppercase(), color = Accent)
        block.points.forEach { point ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("✓", color = Accent, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text(point, color = TextBody, fontSize = 14.sp, lineHeight = 21.sp)
            }
        }
    }
}
