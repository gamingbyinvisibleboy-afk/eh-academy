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
internal fun WarningBlockRenderer(block: LessonBlock.Warning) {
    InfoCard(bg = Color(0xFF130505), border = Color(0xFFFF4444).copy(0.3f)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
            Text("⚠️", fontSize = 16.sp)
            Text(block.text, color = Color(0xFFFFAAAA), fontSize = 14.sp, lineHeight = 21.sp)
        }
    }
}
