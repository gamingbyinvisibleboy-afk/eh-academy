package com.ethicalhacking.core.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * The visual card of an alert dialog (M3 AlertDialog look), as a PLAIN
 * composable. Production dialogs wrap it in `BasicAlertDialog { … }`; portal
 * capture tests render it directly — because dialog overlays live in a separate
 * window that static capture can't grab (see PROJECT_MEMORY §9). Using one
 * shared card means the captured pixels ARE the shipped pixels.
 */
@Composable
fun DialogCard(
    confirmButton: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    dismissButton: (@Composable () -> Unit)? = null,
    title: (@Composable () -> Unit)? = null,
    text: (@Composable () -> Unit)? = null,
    containerColor: Color = Color(0xFF111827),
    titleContentColor: Color = Color.White,
    textContentColor: Color = Color(0xFF8892B0),
) {
    Surface(
        modifier = modifier.widthIn(min = 280.dp, max = 560.dp),
        shape = RoundedCornerShape(28.dp),
        color = containerColor,
    ) {
        Column(Modifier.padding(24.dp)) {
            title?.let {
                CompositionLocalProvider(LocalContentColor provides titleContentColor) {
                    ProvideTextStyle(MaterialTheme.typography.headlineSmall) { it() }
                }
                Spacer(Modifier.height(16.dp))
            }
            text?.let {
                CompositionLocalProvider(LocalContentColor provides textContentColor) {
                    ProvideTextStyle(MaterialTheme.typography.bodyMedium) { it() }
                }
                Spacer(Modifier.height(24.dp))
            }
            Row(
                modifier = Modifier.align(Alignment.End),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                dismissButton?.invoke()
                confirmButton()
            }
        }
    }
}
