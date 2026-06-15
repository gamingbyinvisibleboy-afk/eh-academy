package com.ethicalhacking.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethicalhacking.core.gamification.model.League

@Composable
fun LeagueCard(
    currentLeague: League,
    weeklyXp: Int,
    rank: Int,
    totalInLeague: Int,
    modifier: Modifier = Modifier,
) {
    val leagueColor = Color(currentLeague.color)
    val nextLeague = League.entries.getOrNull(currentLeague.ordinal + 1)
    val fraction = if (nextLeague != null) {
        val range = nextLeague.weeklyXpThreshold - currentLeague.weeklyXpThreshold
        ((weeklyXp - currentLeague.weeklyXpThreshold).toFloat() / range).coerceIn(0f, 1f)
    } else 1f

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF111827), RoundedCornerShape(12.dp))
            .border(1.dp, leagueColor.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
            .padding(16.dp),
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text(currentLeague.label, color = leagueColor, fontWeight = FontWeight.ExtraBold, fontSize = 18.sp)
            Spacer(Modifier.weight(1f))
            Text("#$rank of $totalInLeague", color = Color(0xFF8892B0), fontSize = 12.sp)
        }
        Spacer(Modifier.height(8.dp))
        Text("$weeklyXp XP this week", color = Color.White, fontWeight = FontWeight.Medium, fontSize = 13.sp)
        if (nextLeague != null) {
            Spacer(Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { fraction },
                modifier = Modifier.fillMaxWidth(),
                color = leagueColor,
                trackColor = Color(0xFF1A2233),
            )
            Spacer(Modifier.height(4.dp))
            Text("${nextLeague.weeklyXpThreshold - weeklyXp} XP to ${nextLeague.label}", color = Color(0xFF8892B0), fontSize = 11.sp)
        } else {
            Text("MAX LEAGUE", color = leagueColor, fontWeight = FontWeight.Bold, fontSize = 11.sp)
        }
    }
}
