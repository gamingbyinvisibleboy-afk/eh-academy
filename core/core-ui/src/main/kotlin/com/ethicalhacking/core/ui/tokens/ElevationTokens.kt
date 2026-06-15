package com.ethicalhacking.core.ui.tokens

import androidx.compose.ui.unit.dp

/**
 * Single source of truth for elevation / shadow values.
 * Parsed by tools/generator/parse_tokens.py.
 */
object ElevationTokens {
    val None   =  0.dp
    val Low    =  2.dp
    val Medium =  4.dp
    val High   =  8.dp
    val Modal  = 16.dp
}
