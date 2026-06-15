package com.ethicalhacking.feature.lesson.ui.blocks.shared

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethicalhacking.feature.lesson.ui.*

@Composable
internal fun InfoCard(
    bg: Color     = BgCard,
    border: Color = BorderDim,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth()
            .background(bg, RoundedCornerShape(12.dp))
            .border(1.dp, border, RoundedCornerShape(12.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content,
    )
}

@Composable
internal fun LabelText(text: String, color: Color = TextMuted) {
    Text(text, color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp)
}

@Composable
internal fun CodeBox(code: String) {
    code.lines().forEach { line ->
        Text(
            line,
            modifier = Modifier.fillMaxWidth()
                .background(BgCode, RoundedCornerShape(6.dp))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            color = Accent, fontSize = 15.sp, fontFamily = FontFamily.Monospace,
        )
    }
}

@Composable
internal fun CodeLine(code: String, color: Color = Accent) {
    Text(
        code,
        modifier = Modifier.fillMaxWidth()
            .background(BgCode, RoundedCornerShape(6.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
        color = color, fontSize = 15.sp,
        fontFamily = FontFamily.Monospace, fontWeight = FontWeight.SemiBold,
    )
}
