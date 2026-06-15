package com.ethicalhacking.core.ui.tokens

/**
 * Single source of truth for every color value in the application.
 *
 * Values are raw ARGB ints — pass directly to Color():
 *   val myColor = Color(ColorTokens.BgDark)
 *
 * Parsed by tools/generator/parse_tokens.py to keep the
 * browser preview in exact visual sync with the APK.
 *
 * Rules:
 *   - Never use a raw hex Color() literal anywhere in the codebase.
 *   - Always reference a token here.
 *   - When adding a new color, add it here first.
 */
object ColorTokens {

    // ── Backgrounds ────────────────────────────────────────────────────────────
    val BgDark            = 0xFF0A0E1A.toInt()  // main screen background
    val BgCard            = 0xFF111827.toInt()  // card / surface background
    val BgCode            = 0xFF0D1626.toInt()  // code block background
    val BgSurface         = 0xFF1C2537.toInt()  // elevated surface, input bg
    val BgTopBar          = 0xFF060A14.toInt()  // top-bar background (darker)
    val BgScriptEditor    = 0xFF070D1A.toInt()  // script-mode editor bg
    val BgScriptHeader    = 0xFF0D1A2E.toInt()  // script-mode header strip

    // ── Text ───────────────────────────────────────────────────────────────────
    val TextWhite         = 0xFFE2E8F0.toInt()  // primary / high-emphasis text
    val TextBody          = 0xFFCDD6F4.toInt()  // body text
    val TextMuted         = 0xFF8892B0.toInt()  // secondary / de-emphasized text
    val TextOnPrimary     = 0xFF001A0A.toInt()  // text on primary (green) buttons

    // ── Primary / Accent ───────────────────────────────────────────────────────
    val Primary           = 0xFF00FF88.toInt()  // green accent (Accent / EHPrimary)
    val PrimaryContainer  = 0xFF003319.toInt()
    val Secondary         = 0xFF00B4D8.toInt()  // cyan secondary
    val SecondaryContainer= 0xFF002C3D.toInt()

    // ── Semantic ───────────────────────────────────────────────────────────────
    val Success           = 0xFF00C853.toInt()  // correct answer / ok
    val SuccessBg         = 0xFF061509.toInt()  // success state background
    val Error             = 0xFFFF4444.toInt()  // error / wrong answer
    val ErrorBg           = 0xFF160306.toInt()  // error state background
    val Warning           = 0xFFFFD700.toInt()  // warning / hint yellow
    val WarningBg         = 0xFF1A0D00.toInt()  // warning banner background

    // ── Borders / Outlines ─────────────────────────────────────────────────────
    val BorderDim         = 0xFF1E2A3A.toInt()  // default card border
    val Outline           = 0xFF233554.toInt()  // elevated outline / phone frame

    // ── Course accent palette ──────────────────────────────────────────────────
    val AccentRed         = 0xFFFF4D4D.toInt()
    val AccentOrange      = 0xFFFF9F43.toInt()
    val AccentYellow      = 0xFFFFD700.toInt()
    val AccentGreen       = 0xFF00FF88.toInt()  // same as Primary
    val AccentCyan        = 0xFF00B4D8.toInt()  // same as Secondary
    val AccentBlue        = 0xFF4D79FF.toInt()
    val AccentPurple      = 0xFFBD93F9.toInt()
    val AccentPink        = 0xFFFF79C6.toInt()
    val AccentTeal        = 0xFF1DE9B6.toInt()
    val AccentWhite       = 0xFFCCD6F6.toInt()

    // ── Block label colors ─────────────────────────────────────────────────────
    val LabelBlue         = 0xFF64B5F6.toInt()  // CommandInput / TextQuestion / MCQ label
    val LabelPurple       = 0xFFBD93F9.toInt()  // Assessment / Solution variant
    val LabelOrange       = 0xFFFF6B35.toInt()  // Challenge / RealWorld
    val LabelTipBlue      = 0xFFB0D4F8.toInt()  // Tip text color

    // ── Block body text overrides ──────────────────────────────────────────────
    val BodyHint          = 0xFFFFE878.toInt()  // Hint block body (warm yellow)
    val BodyRealWorldSub  = 0xFFFF9966.toInt()  // RealWorld relevance text
    val BodyOutput        = 0xFFB0C4D8.toInt()  // Terminal output / Example output
    val BodyOutputTree    = 0xFF80C080.toInt()  // TREE format output
    val BodyOutputCode    = 0xFF82B0E8.toInt()  // CODE format output
    val BodyOutputNetwork = 0xFFFFCC66.toInt()  // NETWORK format output

    // ── Script-mode editor dots ────────────────────────────────────────────────
    val DotRed            = 0xFFFF5F56.toInt()  // macOS red traffic-light dot
    val DotYellow         = 0xFFFFBD2E.toInt()
    val DotGreen          = 0xFF27C93F.toInt()
}
