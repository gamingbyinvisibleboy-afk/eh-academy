package com.ethicalhacking.core.ui.tokens

import androidx.compose.ui.unit.dp

/**
 * Single source of truth for all corner radii.
 *
 * Parsed by tools/generator/parse_tokens.py.
 * Usage: RoundedCornerShape(RadiusTokens.Card)
 */
object RadiusTokens {

    val None      =  0.dp
    val XSmall    =  6.dp  // code blocks, chips
    val Small     =  8.dp  // warning banners, small surfaces
    val Card      = 12.dp  // InfoCard / lesson block card
    val Input     = 14.dp  // CommandInput single-line border
    val Option    = 10.dp  // MCQ option row
    val CourseCard= 16.dp  // CourseCard in HomeScreen
    val ScriptInput= 12.dp // Script-mode editor outer border
    val ProgressBar=  3.dp  // progress track and fill
    val Badge     = 50.dp  // pill / badge shape
    val Circle    = 50.dp  // MCQ radio circle, status dots
}
