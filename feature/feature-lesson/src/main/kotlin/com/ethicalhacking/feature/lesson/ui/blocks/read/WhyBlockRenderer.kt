package com.ethicalhacking.feature.lesson.ui.blocks.read

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethicalhacking.feature.lesson.engine.LessonBlock
import com.ethicalhacking.feature.lesson.ui.TextBody
import com.ethicalhacking.feature.lesson.ui.blocks.shared.InfoCard
import com.ethicalhacking.feature.lesson.ui.blocks.shared.LabelText

@Composable
internal fun WhyBlockRenderer(block: LessonBlock.Why) {
    InfoCard(bg = Color(0xFF0E0A00), border = Color(0xFFFFD700).copy(0.25f)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("💡", fontSize = 16.sp)
            LabelText(block.heading.uppercase(), color = Color(0xFFFFD700))
        }
        Text(block.body, color = TextBody, fontSize = 15.sp, lineHeight = 23.sp)
    }
}
