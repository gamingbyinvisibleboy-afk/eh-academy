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
import com.ethicalhacking.core.gamification.model.LevelSystem

@Composable
fun RankBadge(
    totalXp: Int,
    modifier: Modifier = Modifier,
    showXp: Boolean = true,
) {
    val level = LevelSystem.forXp(totalXp)
    val rankColor = when (level.level) {
        1, 2 -> Color(0xFF8892B0)
        3, 4 -> Color(0xFF4EC9B0)
        5, 6 -> Color(0xFFFFD700)
        7, 8 -> Color(0xFFFF6B6B)
        else -> Color(0xFF00FF88)
    }

    Row(
        modifier = modifier
            .background(Color(0xFF111827), RoundedCornerShape(20.dp))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            level.title,
            color = rankColor,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
        )
        if (showXp) {
            Spacer(Modifier.width(8.dp))
            Text("$totalXp XP", color = Color(0xFF8892B0), fontSize = 11.sp)
        }
    }
}
