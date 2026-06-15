package com.ethicalhacking.core.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DailyGoalRing(
    completed: Int,
    target: Int,
    label: String = "today",
    color: Color = Color(0xFF00FF88),
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
) {
    val fraction = if (target > 0) (completed.toFloat() / target).coerceIn(0f, 1f) else 0f
    val trackColor = Color(0xFF1A2233)

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val stroke = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
            drawArc(trackColor, -90f, 360f,   useCenter = false, style = stroke)
            if (fraction > 0f)
                drawArc(color,      -90f, fraction * 360f, useCenter = false, style = stroke)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$completed/$target", fontSize = (size.value * 0.18).sp, fontWeight = FontWeight.Bold, color = color)
            Text(label,               fontSize = (size.value * 0.14).sp, color = Color(0xFF8892B0))
        }
    }
}
