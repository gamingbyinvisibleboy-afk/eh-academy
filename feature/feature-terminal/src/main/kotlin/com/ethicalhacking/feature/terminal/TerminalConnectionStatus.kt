package com.ethicalhacking.feature.terminal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethicalhacking.core.terminal.ConnectionStatus

@Composable
fun TerminalConnectionStatus(
    status: ConnectionStatus,
    modifier: Modifier = Modifier,
) {
    val (dot, label, bg) = when (status) {
        is ConnectionStatus.Connected    -> Triple(Color(0xFF00FF88), "Connected · ${status.username}@${status.host}", Color(0xFF00FF88).copy(0.08f))
        is ConnectionStatus.Connecting   -> Triple(Color(0xFFFFD700), "Connecting…",  Color(0xFFFFD700).copy(0.08f))
        is ConnectionStatus.Reconnecting -> Triple(Color(0xFFFF9F43), "Reconnecting…", Color(0xFFFF9F43).copy(0.08f))
        is ConnectionStatus.Failed       -> Triple(Color(0xFFFF4D4D), "Failed: ${status.error}", Color(0xFFFF4D4D).copy(0.08f))
        is ConnectionStatus.Disconnected -> Triple(Color(0xFF4A5568), "Not connected", Color.Transparent)
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(bg, RoundedCornerShape(8.dp))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(dot, CircleShape)
        )
        Text(label, fontSize = 11.sp, color = dot, fontWeight = FontWeight.Medium)
    }
}
