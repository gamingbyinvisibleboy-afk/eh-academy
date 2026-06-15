package com.ethicalhacking.feature.lesson.ui.blocks.read

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethicalhacking.feature.lesson.engine.LessonBlock
import com.ethicalhacking.feature.lesson.ui.blocks.shared.InfoCard

@Composable
internal fun TipBlockRenderer(block: LessonBlock.Tip) {
    InfoCard(bg = Color(0xFF060C15), border = Color(0xFF64B5F6).copy(0.25f)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
            Text("💡", fontSize = 16.sp)
            Text(block.text, color = Color(0xFFB0D4F8), fontSize = 14.sp, lineHeight = 21.sp)
        }
    }
}
