package com.ethicalhacking.feature.terminal

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import com.ethicalhacking.core.terminal.ConnectionStatus
import com.ethicalhacking.core.terminal.GlobalConnectionState

/**
 * Compact TopAppBar chip — shows animated dot + address (or "SSH").
 * Tapping opens the connection bottom sheet.
 */
@Composable
fun ConnectionStatusChip(
    state: GlobalConnectionState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val color = statusColor(state.status)
    val isConnected = state.status is ConnectionStatus.Connected

    val bg = if (isConnected) Color(0xFF00FF88).copy(0.08f) else Color.Transparent
    val border = if (isConnected) color.copy(0.4f) else Color(0xFF2D3748)

    Row(
        modifier = modifier
            .background(bg, RoundedCornerShape(20.dp))
            .border(1.dp, border, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        ConnectionIndicator(status = state.status, size = 8.dp)

        Column {
            if (isConnected) {
                Text(
                    text = state.displayAddress ?: "SSH",
                    color = color,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 12.sp,
                )
                if (state.uptimeFormatted.isNotEmpty()) {
                    Text(
                        text = state.uptimeFormatted,
                        color = color.copy(0.7f),
                        fontSize = 9.sp,
                        lineHeight = 11.sp,
                    )
                }
            } else {
                Text(
                    text = when (state.status) {
                        is ConnectionStatus.Connecting   -> "Connecting…"
                        is ConnectionStatus.Reconnecting -> "Reconnecting…"
                        is ConnectionStatus.Failed       -> "Error"
                        else                             -> "SSH"
                    },
                    color = color,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        }
    }
}
