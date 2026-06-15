package com.ethicalhacking.feature.lesson.ui.blocks.read

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethicalhacking.feature.lesson.engine.LessonBlock
import com.ethicalhacking.feature.lesson.ui.TextWhite
import com.ethicalhacking.feature.lesson.ui.blocks.shared.InfoCard
import com.ethicalhacking.feature.lesson.ui.blocks.shared.LabelText

@Composable
internal fun RealWorldBlockRenderer(block: LessonBlock.RealWorld) {
    InfoCard(bg = Color(0xFF0E0700), border = Color(0xFFFF6B35).copy(0.25f)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("🌐", fontSize = 16.sp)
            LabelText("REAL WORLD", color = Color(0xFFFF6B35))
        }
        Text(block.scenario, color = TextWhite, fontSize = 15.sp,
            fontWeight = FontWeight.Medium, lineHeight = 23.sp)
        Text(block.relevance, color = Color(0xFFFF9966), fontSize = 13.sp, lineHeight = 20.sp)
    }
}
