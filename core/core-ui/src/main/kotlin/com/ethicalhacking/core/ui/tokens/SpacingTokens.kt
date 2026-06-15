package com.ethicalhacking.core.ui.tokens

import androidx.compose.ui.unit.dp

/**
 * Single source of truth for all spacing values.
 *
 * Parsed by tools/generator/parse_tokens.py — values appear in the
 * browser preview as CSS px values (1dp ≈ 1px at the preview's logical density).
 *
 * Usage:
 *   Modifier.padding(SpacingTokens.CardPadding)
 *   Arrangement.spacedBy(SpacingTokens.BlockGap)
 */
object SpacingTokens {

    // ── Scale ──────────────────────────────────────────────────────────────────
    val None       =  0.dp
    val XXSmall    =  2.dp
    val XSmall     =  4.dp
    val Small      =  6.dp
    val Medium     =  8.dp
    val Large      = 12.dp
    val XLarge     = 16.dp
    val XXLarge    = 20.dp
    val Section    = 24.dp
    val Page       = 32.dp

    // ── Component-specific ────────────────────────────────────────────────────
    val CardPadding        = 14.dp  // InfoCard inner padding
    val CardGap            =  8.dp  // InfoCard vertical arrangement gap
    val BlockGap           = 10.dp  // gap between lesson blocks in the list
    val InputPaddingH      = 16.dp  // CommandInput horizontal padding
    val InputPaddingV      = 16.dp  // CommandInput vertical padding
    val InputGap           = 12.dp  // gap between $ sign and text field
    val TextInputPadding   = 14.dp  // TextQuestion / MultiLine input padding
    val OptionPaddingH     = 14.dp  // MCQ option horizontal padding
    val OptionPaddingV     = 12.dp  // MCQ option vertical padding
    val OptionGap          = 12.dp  // gap between radio circle and option text
    val OptionSpacing      =  8.dp  // vertical gap between MCQ options
    val LabelGap           =  6.dp  // gap between block label and content
    val IconGap            =  8.dp  // gap between icon and label in blocks
    val SectionDividerTop  =  6.dp  // section divider top padding
    val TopBarPaddingH     = 14.dp
    val TopBarPaddingV     =  8.dp
    val BottomNavHeight    = 56.dp
    val CourseCardPadding  = 16.dp
    val CourseCardRadius   = 16.dp  // (also in RadiusTokens but repeated for clarity)
}
