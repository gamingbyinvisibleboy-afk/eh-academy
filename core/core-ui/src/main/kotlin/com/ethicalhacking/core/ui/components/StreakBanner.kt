package com.ethicalhacking.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun StreakBanner(
    streakDays: Int,
    isAtRisk: Boolean,   // true if user hasn't studied yet today and it's evening
    modifier: Modifier = Modifier,
) {
    val bg    = if (isAtRisk) Color(0xFF3D1A00) else Color(0xFF1A2A1A)
    val flame = if (isAtRisk) "🔥" else "🔥"
    val label = if (isAtRisk) "Streak at risk!" else "$streakDays day streak"
    val color = if (isAtRisk) Color(0xFFFF6B35) else Color(0xFFFF9500)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(bg, RoundedCornerShape(10.dp))
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(flame, fontSize = 22.sp)
            Spacer(Modifier.width(8.dp))
            Text(label, color = color, fontWeight = FontWeight.Bold, fontSize = 14.sp)
        }
        if (streakDays > 0) {
            Text("$streakDays", color = color, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
        }
    }
}
