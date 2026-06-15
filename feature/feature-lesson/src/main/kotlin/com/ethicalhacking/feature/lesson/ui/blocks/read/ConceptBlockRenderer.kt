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
internal fun ConceptBlockRenderer(block: LessonBlock.Concept) {
    InfoCard {
        LabelText("CONCEPT")
        Text(block.title, color = TextWhite, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Text(block.body, color = TextBody, fontSize = 15.sp, lineHeight = 23.sp)
    }
}
