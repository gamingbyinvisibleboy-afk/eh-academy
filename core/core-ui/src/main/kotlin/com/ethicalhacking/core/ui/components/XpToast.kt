package com.ethicalhacking.core.ui.components

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

// Drop this in a Box overlay. Pass xpLabel = "+15 XP" to show, null to hide.
@Composable
fun XpToast(
    xpLabel: String?,     // e.g. "+15 XP  Lesson completed" — null = hidden
    modifier: Modifier = Modifier,
    autoDismissMs: Long = 1800,
    onDismiss: () -> Unit = {},
) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(xpLabel) {
        if (xpLabel != null) {
            visible = true
            delay(autoDismissMs)
            visible = false
            delay(300)  // wait for exit animation
            onDismiss()
        } else {
            visible = false
        }
    }

    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = slideInVertically { -40 } + fadeIn(),
        exit  = slideOutVertically { -40 } + fadeOut(),
    ) {
        Box(
            modifier = Modifier
                .background(Color(0xFF1A3A2A), RoundedCornerShape(24.dp))
                .padding(horizontal = 20.dp, vertical = 10.dp),
        ) {
            Text(
                text = xpLabel ?: "",
                color = Color(0xFF00FF88),
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
            )
        }
    }
}
