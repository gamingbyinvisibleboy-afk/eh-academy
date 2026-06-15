package com.ethicalhacking.feature.lesson.ui.blocks.read

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp
import com.ethicalhacking.feature.lesson.engine.LessonBlock
import com.ethicalhacking.feature.lesson.ui.BgCode
import com.ethicalhacking.feature.lesson.ui.blocks.shared.InfoCard
import com.ethicalhacking.feature.lesson.ui.blocks.shared.LabelText

/**
 * Renders a read-only Output block. Visual treatment switches on [LessonBlock.OutputFormat]:
 *
 *   TERMINAL — monospace on a dark card (default)
 *   TREE     — monospace with a muted green that reads as directory output
 *   TABLE    — slightly lighter monospace to suit aligned columns
 *   CODE     — monospace with a blue accent for code-like output
 *   NETWORK  — monospace in amber to evoke network/packet data
 *
 * All formats render in the same InfoCard shell for visual consistency.
 * The lesson author picks the format; the student sees the right color immediately.
 */
@Composable
internal fun OutputBlockRenderer(block: LessonBlock.Output) {
    val textColor = when (block.format) {
        LessonBlock.OutputFormat.TERMINAL -> Color(0xFFB0C4D8)
        LessonBlock.OutputFormat.TREE     -> Color(0xFF80C080)
        LessonBlock.OutputFormat.TABLE    -> Color(0xFFCDD6F4)
        LessonBlock.OutputFormat.CODE     -> Color(0xFF82B0E8)
        LessonBlock.OutputFormat.NETWORK  -> Color(0xFFFFCC66)
    }
    InfoCard(bg = BgCode) {
        LabelText(block.label.uppercase())
        Text(block.text, color = textColor, fontSize = 13.sp,
            fontFamily = FontFamily.Monospace, lineHeight = 19.sp)
    }
}
