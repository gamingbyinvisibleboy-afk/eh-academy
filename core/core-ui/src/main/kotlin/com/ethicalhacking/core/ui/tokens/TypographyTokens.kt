package com.ethicalhacking.core.ui.tokens

import androidx.compose.ui.unit.sp

/**
 * Single source of truth for all font sizes and line heights.
 *
 * Parsed by tools/generator/parse_tokens.py (values in sp).
 * FontWeight constants must be referenced symbolically; weights are
 * documented as comments for the preview tool.
 *
 * Usage:
 *   Text("hello", fontSize = TypographyTokens.Body, lineHeight = TypographyTokens.BodyLine)
 */
object TypographyTokens {

    // ── Display / Headline ─────────────────────────────────────────────────────
    val Display       = 36.sp  // weight: Bold
    val HeadlineLarge = 28.sp  // weight: Bold
    val HeadlineMed   = 22.sp  // weight: SemiBold

    // ── Title ──────────────────────────────────────────────────────────────────
    val TitleLarge    = 18.sp  // weight: Bold     home hero, screen titles
    val Title         = 15.sp  // weight: Medium   card titles, topbar title

    // ── Body ───────────────────────────────────────────────────────────────────
    val BodyLarge     = 15.sp  // weight: Normal   Why / Concept / RealWorld body
    val BodyLargeLine = 23.sp
    val Body          = 14.sp  // weight: Normal   most block body text
    val BodyLine      = 21.sp
    val BodySmall     = 13.sp  // weight: Normal   small annotations, output text
    val BodySmallLine = 20.sp

    // ── Block-specific title text ──────────────────────────────────────────────
    val BlockPrompt   = 17.sp  // weight: Medium   interactive block prompt/question
    val BlockPromptLine = 25.sp
    val BlockTitle    = 17.sp  // weight: Bold     Concept title
    val TheoryTitle   = 16.sp  // weight: SemiBold Theory block title

    // ── Code ───────────────────────────────────────────────────────────────────
    val Code          = 15.sp  // weight: SemiBold  CodeBox / CodeLine
    val CodeSmall     = 13.sp  // weight: Normal   output text, example output
    val CodeSmallLine = 19.sp
    val InputField    = 19.sp  // weight: Normal   CommandInput input text
    val DollarSign    = 20.sp  // weight: Bold     CommandInput $ symbol

    // ── Labels / Chips ─────────────────────────────────────────────────────────
    val Label         = 10.sp  // weight: Bold   LabelText, letter-spacing 1.5sp
    val LabelSpacing  =  1.5.sp
    val Chip          = 10.sp  // weight: Normal  chip text

    // ── Icon ───────────────────────────────────────────────────────────────────
    val BlockIcon     = 16.sp  // emoji icon in block header rows
}
