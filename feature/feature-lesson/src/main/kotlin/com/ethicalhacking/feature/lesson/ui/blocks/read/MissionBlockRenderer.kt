package com.ethicalhacking.feature.lesson.ui.blocks.read

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethicalhacking.feature.lesson.engine.LessonBlock
import com.ethicalhacking.feature.lesson.ui.*

/**
 * Renders a [LessonBlock.Mission] — the ops-style briefing that opens a lesson.
 *
 * Layout (top → bottom):
 *   ◆ MISSION NN        kicker, cyan, mono-tracked
 *   <objective>         large bold headline
 *   ┌ 🎯 TARGET ──────┐ bordered, glowing target box (hidden when target blank)
 *   │ example.com     │
 *   └─────────────────┘
 *   [🔧 tool] [⏱ Nm] [⚡ +N XP]   stat chips (each hidden when its data is empty)
 *   <briefing>          muted paragraph hook
 */
@Composable
internal fun MissionBlockRenderer(block: LessonBlock.Mission) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        // ── kicker: ◆ MISSION 01 ─────────────────────────────────────────────
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("◆", color = AccentCyan, fontSize = 13.sp)
            Text(
                "MISSION ${block.missionNumber.toString().padStart(2, '0')}",
                color = AccentCyan,
                fontSize = 14.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 3.sp,
            )
        }

        // ── objective headline ───────────────────────────────────────────────
        Text(
            block.objective,
            color = TextWhite,
            fontSize = 30.sp,
            fontWeight = FontWeight.Black,
            lineHeight = 36.sp,
        )

        // ── target box ────────────────────────────────────────────────────────
        if (block.target.isNotBlank()) {
            Column(
                modifier = Modifier.fillMaxWidth()
                    .background(BgCode, RoundedCornerShape(16.dp))
                    .border(1.5.dp, AccentCyan, RoundedCornerShape(16.dp))
                    .padding(horizontal = 18.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    "🎯 TARGET",
                    color = TextMuted,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                )
                Text(
                    block.target,
                    color = TextWhite,
                    fontSize = 24.sp,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        // ── stat chips ──────────────────────────────────────────────────────
        val hasChips = block.tool.isNotBlank() || block.durationMin > 0 || block.xpReward > 0
        if (hasChips) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                if (block.tool.isNotBlank()) StatChip("🔧 ${block.tool}")
                if (block.durationMin > 0) StatChip("⏱ ${block.durationMin} min")
                if (block.xpReward > 0) StatChip("⚡ +${block.xpReward} XP", accent = ColorGold)
            }
        }

        // ── briefing paragraph ────────────────────────────────────────────────
        if (block.briefing.isNotBlank()) {
            Text(
                block.briefing,
                color = TextMuted,
                fontSize = 15.sp,
                lineHeight = 24.sp,
            )
        }
    }
}

@Composable
private fun StatChip(text: String, accent: Color = TextBody) {
    Text(
        text,
        modifier = Modifier
            .background(BgSurface, RoundedCornerShape(20.dp))
            .border(1.dp, if (accent == TextBody) BorderOutline else accent.copy(0.45f), RoundedCornerShape(20.dp))
            .padding(horizontal = 16.dp, vertical = 9.dp),
        color = accent,
        fontSize = 14.sp,
        fontWeight = FontWeight.SemiBold,
    )
}
