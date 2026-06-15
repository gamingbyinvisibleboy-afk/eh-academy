package com.ethicalhacking.core.ui.semantics

import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.SemanticsPropertyReceiver
import androidx.compose.ui.semantics.semantics

/**
 * The bridge between the locked stable-ID contract and the live Compose UI.
 *
 * Tag any composable with its registry ID:
 *
 *     Icon(..., modifier = Modifier.stableId("HOME.TOPBAR.SEARCH_ICON"))
 *
 * The screenshot/layout capture (Roborazzi) walks the semantics tree, reads
 * this property, and emits the element's REAL bounds keyed by this exact ID.
 * The portal then shows the real Compose render instead of an HTML mock.
 *
 * This is a semantics-only modifier — it has zero visual effect and ships
 * harmlessly in the production app. It is intentionally NOT `testTag`, so it
 * never interferes with existing UI tests or semantics merging.
 */
val StableIdKey = SemanticsPropertyKey<String>(
    name = "StableId",
    mergePolicy = { parentValue, _ -> parentValue }, // outermost tag wins
)

var SemanticsPropertyReceiver.stableId: String
    get() = throw UnsupportedOperationException("stableId is write-only")
    set(value) {
        this[StableIdKey] = value
    }

/** Tag a composable with its stable registry ID for layout/screenshot capture. */
fun Modifier.stableId(id: String): Modifier =
    this.semantics { this.stableId = id }
