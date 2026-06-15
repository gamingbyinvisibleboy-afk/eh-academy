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
import com.ethicalhacking.feature.lesson.ui.blocks.shared.LabelText

@Composable
internal fun HintBlockRenderer(block: LessonBlock.Hint) {
    InfoCard(bg = Color(0xFF0D0A00), border = Color(0xFFFFD700).copy(0.3f)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Top) {
            Text("🔍", fontSize = 16.sp)
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                LabelText("HINT", color = Color(0xFFFFD700))
                Text(block.text, color = Color(0xFFFFE878), fontSize = 14.sp, lineHeight = 21.sp)
            }
        }
    }
}
