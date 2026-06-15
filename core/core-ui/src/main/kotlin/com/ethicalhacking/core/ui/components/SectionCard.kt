package com.ethicalhacking.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Duolingo-style section card — the shared visual for HOME.SECTION_CARD.
 *
 * One solid rounded card in [accentColor] (so it adopts the active course),
 * sitting on a darker 3D bottom lip, split by a vertical divider into TWO
 * tappable containers:
 *   • LEFT  — [title] + [subtitle]; tap = [onJump].
 *   • RIGHT — guidebook icon; tap = [onOpenNotes].
 *
 * Tagging is left to the caller via [modifier] / [jumpModifier] /
 * [guidebookModifier], so the SINGLE tagged HOME.SECTION_CARD lives on the home
 * screen while the per-topic course cards reuse the same visual UNTAGGED (no
 * duplicate stable IDs).
 */
@Composable
fun SectionCard(
    title: String,
    subtitle: String,
    accentColor: Color,
    onJump: () -> Unit,
    onOpenNotes: () -> Unit,
    modifier: Modifier = Modifier,
    jumpModifier: Modifier = Modifier,
    guidebookModifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(16.dp)
    val lipColor = lerp(accentColor, Color.Black, 0.30f)        // darker 3D bottom edge
    // Readable text on a light OR vivid accent.
    val onAccent = if (accentColor.luminance() > 0.55f) Color(0xFF0A0E1A) else Color.White
    val subColor = onAccent.copy(alpha = 0.78f)
    val dividerColor = onAccent.copy(alpha = 0.22f)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp),                            // room reveals the lip
    ) {
        Box(
            Modifier
                .matchParentSize()
                .offset(y = 4.dp)
                .clip(shape)
                .background(lipColor),
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(accentColor),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = jumpModifier
                    .weight(1f)
                    .clickable(onClick = onJump)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Text(
                    text = title,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = onAccent,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = subColor,
                )
            }
            Box(
                Modifier
                    .width(1.dp)
                    .height(46.dp)
                    .background(dividerColor),
            )
            Box(
                modifier = guidebookModifier
                    .clickable(onClick = onOpenNotes)
                    .padding(horizontal = 18.dp, vertical = 18.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.MenuBook,
                    contentDescription = "Module notes",
                    tint = onAccent,
                )
            }
        }
    }
}
