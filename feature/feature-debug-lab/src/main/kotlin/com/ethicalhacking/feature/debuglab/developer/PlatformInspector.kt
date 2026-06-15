package com.ethicalhacking.feature.debuglab.developer

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.ClipboardManager
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethicalhacking.core.registry.PlatformEntry
import com.ethicalhacking.core.registry.RegistryHub
import com.ethicalhacking.core.ui.semantics.stableId

// ── Inspector mode state ──────────────────────────────────────────────────────

/**
 * Provides inspector-mode toggle to all descendants.
 * When true, every `.inspectable()` composable shows a coloured border
 * and becomes tappable to reveal its metadata panel.
 */
val LocalInspectorEnabled = compositionLocalOf { false }

/**
 * Mutable state that controls inspector mode at the app level.
 * Hold this in a remember { } at the root of your NavHost and pass it down.
 */
class InspectorController {
    var isEnabled by mutableStateOf(false)
    var inspectedEntry by mutableStateOf<PlatformEntry?>(null)

    fun inspect(entry: PlatformEntry) { inspectedEntry = entry }
    fun dismiss() { inspectedEntry = null }
    fun toggle() { isEnabled = !isEnabled; if (!isEnabled) dismiss() }
}

// ── Inspectable modifier ──────────────────────────────────────────────────────

/**
 * Marks any composable as inspectable.
 *
 * When [LocalInspectorEnabled] is true the composable receives a cyan border
 * and becomes tappable. Tapping shows its metadata in [InspectorPanel].
 *
 * When inspector mode is off this modifier is a no-op — zero overhead in
 * production.
 *
 * Usage:
 *   Box(modifier = Modifier.inspectable("HOME.TOPBAR.SSH_STATUS", controller)) { ... }
 */
@Composable
fun Modifier.inspectable(
    platformId: String,
    controller: InspectorController,
): Modifier {
    if (!LocalInspectorEnabled.current) return this
    val entry = remember(platformId) { RegistryHub.findById(platformId) }
    val accentColor = if (entry != null) Color(0xFF00BFFF) else Color(0xFFFF6B35)
    return this
        .border(1.dp, accentColor.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
        .clickable(
            indication = null,
            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
        ) {
            if (entry != null) controller.inspect(entry)
        }
}

// ── Inspector panel (bottom sheet) ───────────────────────────────────────────

/**
 * Floating inspector panel shown when a component is tapped in inspector mode.
 * Displays stable ID, type, parent, description, metadata map, and source file.
 * Provides a one-tap "Copy ID" action.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InspectorPanel(
    controller: InspectorController,
) {
    val entry = controller.inspectedEntry ?: return
    val clipboard: ClipboardManager = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = controller::dismiss,
        containerColor = Color(0xFF0D1B2E),
        tonalElevation = 0.dp,
    ) {
        InspectorPanelContent(
            entry = entry,
            copied = copied,
            onCopy = {
                clipboard.setText(AnnotatedString(entry.id))
                copied = true
            },
            onDismiss = controller::dismiss,
        )
    }
}

/**
 * The inspector sheet's content, extracted so portal capture can render it
 * outside the ModalBottomSheet overlay (PROJECT_MEMORY §8 recipe). Tagged
 * "FEATURE.PLATFORM_INSPECTOR.SHEET" — opens when tapping an inspectable
 * element in inspector mode.
 */
@Composable
fun InspectorPanelContent(
    entry: PlatformEntry,
    copied: Boolean,
    onCopy: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 32.dp)
            .stableId("FEATURE.PLATFORM_INSPECTOR.SHEET"),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
            // Header
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Default.Info, null, tint = Color(0xFF00BFFF), modifier = Modifier.size(20.dp))
                    Text(
                        "Inspector",
                        color = Color(0xFF00BFFF),
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, null, tint = Color(0xFF8892B0))
                }
            }

            HorizontalDivider(color = Color(0xFF1E2A3A))

            // Stable ID + copy
            InspectorField("Stable ID") {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        entry.id,
                        color = Color(0xFF00FF88),
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                        modifier = Modifier.weight(1f),
                    )
                    TextButton(onClick = onCopy) {
                        Text(if (copied) "Copied ✓" else "Copy", color = Color(0xFF00BFFF), fontSize = 12.sp)
                    }
                }
            }

            InspectorField("Name") { FieldValue(entry.displayName) }
            InspectorField("Type") { TypeChip(entry.type.name) }
            entry.parentId?.let { parentId -> InspectorField("Parent") { FieldValue(parentId) } }
            if (entry.description.isNotBlank()) InspectorField("Description") { FieldValue(entry.description) }
            if (entry.sourceFile.isNotBlank()) InspectorField("Source") { FieldValue(entry.sourceFile) }
            if (entry.tags.isNotEmpty()) {
                InspectorField("Tags") {
                    Text(
                        entry.tags.joinToString(", "),
                        color = Color(0xFF8892B0),
                        fontSize = 12.sp,
                    )
                }
            }
            if (entry.metadata.isNotEmpty()) {
                InspectorField("Metadata") {
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        entry.metadata.forEach { (k, v) ->
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text(k, color = Color(0xFF8892B0), fontSize = 11.sp, modifier = Modifier.width(90.dp))
                                Text(v, color = Color(0xFFE2E8F0), fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                }
            }
            InspectorField("Version") { FieldValue("v${entry.version}") }
    }
}

// ── Inspector FAB ─────────────────────────────────────────────────────────────

/**
 * Floating action button that toggles inspector mode on/off.
 * Place this inside a Box that fills the screen.
 */
@Composable
fun InspectorToggleFab(
    controller: InspectorController,
    modifier: Modifier = Modifier,
) {
    FloatingActionButton(
        onClick = controller::toggle,
        modifier = modifier,
        containerColor = if (controller.isEnabled) Color(0xFF00BFFF) else Color(0xFF1E2A3A),
        contentColor = if (controller.isEnabled) Color(0xFF0A0E1A) else Color(0xFF8892B0),
        shape = RoundedCornerShape(14.dp),
    ) {
        Text(
            text = if (controller.isEnabled) "🔍" else "🔬",
            fontSize = 20.sp,
        )
    }
}

// ── Private helpers ────────────────────────────────────────────────────────────

@Composable
private fun InspectorField(label: String, content: @Composable () -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(label.uppercase(), color = Color(0xFF4A5568), fontSize = 10.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
        content()
    }
}

@Composable
private fun FieldValue(text: String) {
    Text(text, color = Color(0xFFE2E8F0), fontSize = 13.sp)
}

@Composable
private fun TypeChip(type: String) {
    Box(
        modifier = Modifier
            .background(Color(0xFF1E2A3A), RoundedCornerShape(6.dp))
            .padding(horizontal = 8.dp, vertical = 3.dp),
    ) {
        Text(type, color = Color(0xFFFFD700), fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
    }
}
