package com.ethicalhacking.core.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun HeartsRow(
    current: Int,
    max: Int = 5,
    minutesUntilRefill: Long = 0,
    modifier: Modifier = Modifier,
) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        repeat(max) { i ->
            Text(
                text = if (i < current) "❤️" else "🖤",
                fontSize = 18.sp,
                modifier = Modifier.padding(end = 2.dp),
            )
        }
        if (current < max && minutesUntilRefill > 0) {
            Spacer(Modifier.width(8.dp))
            Text(
                "+1 in ${minutesUntilRefill}m",
                color = Color(0xFF8892B0),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}
