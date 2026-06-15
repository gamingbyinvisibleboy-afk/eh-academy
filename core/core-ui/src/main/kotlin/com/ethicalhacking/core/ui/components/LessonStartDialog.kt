package com.ethicalhacking.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog

/**
 * Duolingo-style "open a lesson" popup. Tapping any lesson node shows this:
 * the parent module name, the lesson title, the XP reward, and a big START
 * button. Shared by every course path so the experience is identical everywhere.
 *
 * @param moduleName parent module/topic title (the node's parent)
 * @param lessonTitle the lesson title
 * @param xp XP awarded for completing the lesson
 * @param accent the active course's accent colour
 * @param locked when true the lesson isn't reachable yet (START disabled)
 */
@Composable
fun LessonStartDialog(
    moduleName: String,
    lessonTitle: String,
    xp: Int,
    accent: Color,
    onStart: () -> Unit,
    onDismiss: () -> Unit,
    locked: Boolean = false,
    typeLabel: String = "",
    teaches: String = "",
) {
    val onAccent = if (accent.luminanceApprox() > 0.55f) Color(0xFF04141A) else Color.White
    Dialog(onDismissRequest = onDismiss) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = Color(0xFF131C26),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(horizontal = 24.dp, vertical = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    moduleName.uppercase(),
                    color = accent,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp,
                    textAlign = TextAlign.Center,
                )
                Text(
                    lessonTitle,
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    lineHeight = 30.sp,
                )
                if (teaches.isNotBlank()) {
                    Text(
                        "You'll learn: $teaches",
                        color = Color(0xFF9FB3C8),
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                        lineHeight = 19.sp,
                    )
                }
                if (typeLabel.isNotBlank()) {
                    Text(
                        typeLabel,
                        color = accent,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .background(accent.copy(0.14f), RoundedCornerShape(20.dp))
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                    )
                }
                // XP pill
                Text(
                    "⚡ +$xp XP",
                    color = Color(0xFFFFD166),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .background(Color(0x33FFD166), RoundedCornerShape(20.dp))
                        .padding(horizontal = 16.dp, vertical = 7.dp),
                )
                if (locked) {
                    Text(
                        "Coming soon",
                        color = Color(0xFF8AA0B2),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center,
                    )
                }
                Button(
                    onClick = onStart,
                    enabled = !locked,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .padding(top = 6.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = accent,
                        disabledContainerColor = Color(0xFF1C2630),
                    ),
                ) {
                    Text(
                        if (locked) "LOCKED" else "START",
                        color = if (locked) Color(0xFF5D7184) else onAccent,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp,
                    )
                }
            }
        }
    }
}

/** Cheap perceived-luminance check to pick readable text on the accent. */
private fun Color.luminanceApprox(): Float = 0.299f * red + 0.587f * green + 0.114f * blue
