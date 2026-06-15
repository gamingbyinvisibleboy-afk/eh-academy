package com.ethicalhacking.core.billing.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LockOverlay(
    courseTitle: String,
    priceDisplay: String,
    onUnlockClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xCC0A0E1A)),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .background(Color(0xFF111827), RoundedCornerShape(20.dp))
                .padding(32.dp),
        ) {
            Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFFFF9F43), modifier = Modifier.size(48.dp))
            Spacer(Modifier.height(16.dp))
            Text("Unlock $courseTitle", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Color.White)
            Text(
                "Get full access to all topics & lessons",
                fontSize = 13.sp,
                color = Color(0xFF8892B0),
                modifier = Modifier.padding(top = 8.dp, bottom = 20.dp),
            )
            Button(
                onClick = onUnlockClick,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFF9F43)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("Unlock for $priceDisplay", fontWeight = FontWeight.Bold, color = Color.Black)
            }
        }
    }
}
