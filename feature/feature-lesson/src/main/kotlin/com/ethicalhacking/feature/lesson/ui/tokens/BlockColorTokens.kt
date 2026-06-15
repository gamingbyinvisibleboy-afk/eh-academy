package com.ethicalhacking.feature.lesson.ui.tokens

import androidx.compose.ui.graphics.Color
import com.ethicalhacking.core.ui.tokens.ColorTokens

/**
 * Visual spec for every lesson block type — background, border, label color, body color.
 *
 * Each entry has a companion CSS annotation used by tools/generator/parse_tokens.py
 * to keep the browser preview in exact visual sync with the APK.
 *
 * Annotation format (on the line above each group):
 *   // block: TYPE bg=#RRGGBB border=rgba(R,G,B,A) label=#RRGGBB body=#RRGGBB
 *
 * Parsed by parse_tokens.py → embedded in registry.json → read by generate_interactive.py.
 * Do NOT change the annotation format without updating the parser.
 */
internal object BlockColorTokens {

    // ── Read-only blocks ───────────────────────────────────────────────────────

    // block: Why bg=#0E0A00 border=rgba(255,215,0,0.25) label=#FFD700 body=#FFE878
    val WhyBg           = Color(0xFF0E0A00)
    val WhyBorder       = Color(ColorTokens.Warning).copy(alpha = 0.25f)
    val WhyLabel        = Color(ColorTokens.Warning)
    val WhyBody         = Color(0xFFFFE878)

    // block: Hint bg=#0D0A00 border=rgba(255,215,0,0.3) label=#FFD700 body=#FFE878
    val HintBg          = Color(0xFF0D0A00)
    val HintBorder      = Color(ColorTokens.Warning).copy(alpha = 0.3f)
    val HintLabel       = Color(ColorTokens.Warning)
    val HintBody        = Color(0xFFFFE878)

    // block: Tip bg=#060C15 border=rgba(100,181,246,0.25) label=#B0D4F8 body=#B0D4F8
    val TipBg           = Color(0xFF060C15)
    val TipBorder       = Color(ColorTokens.LabelBlue).copy(alpha = 0.25f)
    val TipLabel        = Color(ColorTokens.LabelTipBlue)
    val TipBody         = Color(ColorTokens.LabelTipBlue)

    // block: Warning bg=#130505 border=rgba(255,68,68,0.3) label=#FF4444 body=#FFAAAA
    val WarningBg       = Color(0xFF130505)
    val WarningBorder   = Color(ColorTokens.Error).copy(alpha = 0.3f)
    val WarningLabel    = Color(ColorTokens.Error)
    val WarningBody     = Color(0xFFFFAAAA)

    // block: RealWorld bg=#0E0700 border=rgba(255,107,53,0.25) label=#FF6B35 body=#FF9966
    val RealWorldBg     = Color(0xFF0E0700)
    val RealWorldBorder = Color(ColorTokens.LabelOrange).copy(alpha = 0.25f)
    val RealWorldLabel  = Color(ColorTokens.LabelOrange)
    val RealWorldScenario = Color(ColorTokens.TextWhite)
    val RealWorldBody   = Color(ColorTokens.BodyRealWorldSub)

    // block: Solution bg=#080310 border=rgba(124,77,255,0.3) label=#7C4DFF body=#CDD6F4
    val SolutionBg      = Color(0xFF080310)
    val SolutionBorder  = Color(0xFF7C4DFF).copy(alpha = 0.3f)
    val SolutionLabel   = Color(0xFF7C4DFF)
    val SolutionBody    = Color(ColorTokens.TextBody)

    // block: Summary bg=#050F08 border=rgba(0,255,136,0.2) label=#00FF88 body=#CDD6F4
    val SummaryBg       = Color(0xFF050F08)
    val SummaryBorder   = Color(ColorTokens.Primary).copy(alpha = 0.2f)
    val SummaryLabel    = Color(ColorTokens.Primary)
    val SummaryBody     = Color(ColorTokens.TextBody)

    // block: Concept bg=#111827 border=#1E2A3A label=#8892B0 body=#CDD6F4
    val ConceptBg       = Color(ColorTokens.BgCard)
    val ConceptBorder   = Color(ColorTokens.BorderDim)
    val ConceptLabel    = Color(ColorTokens.TextMuted)
    val ConceptTitle    = Color(ColorTokens.TextWhite)
    val ConceptBody     = Color(ColorTokens.TextBody)

    // block: Theory bg=#111827 border=#1E2A3A label=#8892B0 body=#CDD6F4
    val TheoryBg        = Color(ColorTokens.BgCard)
    val TheoryBorder    = Color(ColorTokens.BorderDim)
    val TheoryLabel     = Color(ColorTokens.TextMuted)
    val TheoryTitle     = Color(ColorTokens.TextWhite)
    val TheoryBody      = Color(ColorTokens.TextBody)

    // block: Usage bg=#111827 border=#1E2A3A label=#8892B0 body=#CDD6F4
    val UsageBg         = Color(ColorTokens.BgCard)
    val UsageBorder     = Color(ColorTokens.BorderDim)

    // block: Example bg=#0D1626 border=#1E2A3A label=#8892B0 code=#00FF88 output=#B0C4D8
    val ExampleBg       = Color(ColorTokens.BgCode)
    val ExampleBorder   = Color(ColorTokens.BorderDim)
    val ExampleOutput   = Color(ColorTokens.BodyOutput)

    // block: Output bg=#0D1626 border=#1E2A3A label=#8892B0
    val OutputBg        = Color(ColorTokens.BgCode)
    val OutputBorder    = Color(ColorTokens.BorderDim)

    // ── Interactive blocks ─────────────────────────────────────────────────────

    // block: CommandInput bg=#0D1626 border=#1E2A3A label=#64B5F6 body=#E2E8F0
    val CommandInputBg      = Color(ColorTokens.BgCode)
    val CommandInputBorder  = Color(ColorTokens.BorderDim)
    val CommandInputLabel   = Color(ColorTokens.LabelBlue)

    // block: TextQuestion bg=#060C15 border=rgba(100,181,246,0.25) label=#64B5F6 body=#E2E8F0
    val TextQuestionBg      = Color(0xFF060C15)
    val TextQuestionBorder  = Color(ColorTokens.LabelBlue).copy(alpha = 0.25f)
    val TextQuestionLabel   = Color(ColorTokens.LabelBlue)

    // block: MultipleChoice bg=#111827 border=rgba(189,147,249,0.25) label=#BD93F9 body=#E2E8F0
    val MultipleChoiceBg    = Color(ColorTokens.BgCard)
    val MultipleChoiceBorder= Color(ColorTokens.AccentPurple).copy(alpha = 0.25f)
    val MultipleChoiceLabel = Color(ColorTokens.AccentPurple)

    // block: Challenge bg=#0D0700 border=rgba(255,107,53,0.3) label=#FF6B35 body=#E2E8F0
    val ChallengeBg         = Color(0xFF0D0700)
    val ChallengeBorder     = Color(ColorTokens.LabelOrange).copy(alpha = 0.3f)
    val ChallengeLabel      = Color(ColorTokens.LabelOrange)

    // block: Assessment bg=#080310 border=rgba(124,77,255,0.3) label=#7C4DFF body=#E2E8F0
    val AssessmentBg        = Color(0xFF080310)
    val AssessmentBorder    = Color(0xFF7C4DFF).copy(alpha = 0.3f)
    val AssessmentLabel     = Color(0xFF7C4DFF)
}
