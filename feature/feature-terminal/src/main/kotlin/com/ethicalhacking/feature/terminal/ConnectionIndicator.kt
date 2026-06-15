package com.ethicalhacking.feature.terminal

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ethicalhacking.core.terminal.ConnectionStatus

/** Animated dot representing the current connection state. */
@Composable
fun ConnectionIndicator(
    status: ConnectionStatus,
    size: Dp = 10.dp,
    modifier: Modifier = Modifier,
) {
    val color = statusColor(status)

    val pulse = rememberInfiniteTransition(label = "conn_pulse")
    val scale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = if (status is ConnectionStatus.Connecting || status is ConnectionStatus.Reconnecting) 1.4f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "conn_scale",
    )
    val glowScale by pulse.animateFloat(
        initialValue = 1f,
        targetValue = if (status is ConnectionStatus.Connected) 1.6f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glow_scale",
    )

    Box(modifier = modifier) {
        // Outer glow ring (Connected only)
        if (status is ConnectionStatus.Connected) {
            Box(
                modifier = Modifier
                    .size(size)
                    .scale(glowScale)
                    .background(color.copy(alpha = 0.25f), CircleShape),
            )
        }
        // Core dot
        Box(
            modifier = Modifier
                .size(size)
                .scale(if (status is ConnectionStatus.Connecting || status is ConnectionStatus.Reconnecting) scale else 1f)
                .background(color, CircleShape),
        )
    }
}

fun statusColor(status: ConnectionStatus): Color = when (status) {
    is ConnectionStatus.Connected    -> Color(0xFF00FF88)
    is ConnectionStatus.Connecting   -> Color(0xFFFFD700)
    is ConnectionStatus.Reconnecting -> Color(0xFFFF9F43)
    is ConnectionStatus.Failed       -> Color(0xFFFF4D4D)
    is ConnectionStatus.Disconnected -> Color(0xFF4A5568)
}
