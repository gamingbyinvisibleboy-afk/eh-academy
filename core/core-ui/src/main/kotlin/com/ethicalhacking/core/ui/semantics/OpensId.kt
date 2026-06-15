package com.ethicalhacking.core.ui.semantics

import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.semantics

/**
 * The interaction-graph twin of [stableId]: tags a composable with the stable
 * ID of whatever tapping it OPENS (a bottom sheet, dialog, or screen).
 *
 *     IconButton(
 *         onClick = onSwitcherClick,
 *         modifier = Modifier
 *             .stableId("HOME.TOPBAR.COURSE_SWITCHER")
 *             .opensId("HOME.TOPBAR.COURSE_SWITCHER.SHEET"),
 *     ) { … }
 *
 * The layout capture reads this property and writes an `opens` edge into every
 * node's layout JSON — so even auto-derived leaf nodes in the portal carry a
 * "tapping this opens → X" link. The portal renders the edge and the build's
 * edge check verifies the target exists (no dead ends).
 *
 * Semantics-only: zero visual effect, ships harmlessly in production.
 */
val OpensIdKey = SemanticsPropertyKey<String>(
    name = "OpensId",
    mergePolicy = { parentValue, _ -> parentValue }, // outermost tag wins
)

var SemanticsPropertyReceiver.opensId: String
    get() = throw UnsupportedOperationException("opensId is write-only")
    set(value) {
        this[OpensIdKey] = value
    }

/** Tag a composable with the stable ID of the sheet/dialog/screen it opens. */
fun Modifier.opensId(targetId: String): Modifier =
    this.semantics { this.opensId = targetId }
