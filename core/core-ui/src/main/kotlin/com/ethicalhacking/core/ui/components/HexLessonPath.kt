package com.ethicalhacking.core.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethicalhacking.core.ui.semantics.stableId

// ── Shared hexagon "snake" lesson path ─────────────────────────────────────
// Every course renders its lessons through this: glowing hexagons weaving down
// an S-curve, joined by a solid neon trail for completed lessons that fades to
// a faint dotted line for locked ones. Each module ends on a gold MODULE BOSS
// hexagon. Lightweight data classes keep core-ui free of feature models.

data class HexLessonItem(val id: String, val title: String, val type: String, val durationMin: Int)
data class HexModuleItem(val id: String, val title: String, val lessons: List<HexLessonItem>)

private enum class HexState { COMPLETED, CURRENT, LOCKED }

// Weave fractions of the row width for the S-curve (one hexagon per row).
private val HEX_WEAVE = floatArrayOf(0.72f, 0.5f, 0.28f, 0.5f)
private const val HEX_BOSS_X = 0.5f
private val TRAIL_LOCKED = Color(0xFF2F3C58)

// Pointy-top hexagon.
private val HexShape = GenericShape { s: Size, _: LayoutDirection ->
    moveTo(s.width * 0.5f, 0f)
    lineTo(s.width, s.height * 0.25f)
    lineTo(s.width, s.height * 0.75f)
    lineTo(s.width * 0.5f, s.height)
    lineTo(0f, s.height * 0.75f)
    lineTo(0f, s.height * 0.25f)
    close()
}

private data class TypeMeta(val emoji: String, val label: String, val color: Color)

private fun typeMeta(type: String): TypeMeta {
    val t = type.lowercase()
    return when {
        "quiz" in t || "assessment" in t || "test" in t -> TypeMeta("❓", "QUIZ", Color(0xFFFFD700))
        "challenge" in t || "ctf" in t || "capstone" in t -> TypeMeta("🚩", "CTF", Color(0xFFFF4D4D))
        "lab" in t || "practice" in t || "interactive" in t || "exercise" in t || "hands" in t ->
            TypeMeta("🧪", "LAB", Color(0xFF00FF88))
        "video" in t || "watch" in t -> TypeMeta("🎬", "VIDEO", Color(0xFFBD93F9))
        else -> TypeMeta("📖", "READ", Color(0xFF4D79FF))
    }
}

/**
 * Emits the full hexagon snake (module headers + lesson hexagons + boss nodes)
 * into a [LazyListScope]. Call from any course screen's `LazyColumn`.
 *
 * Pass [idPrefix] (e.g. "SCREEN.HOME") to tag each module header and lesson
 * hexagon with a real stable ID + accessible name (the module / lesson title).
 * The portal capture then names them by their REAL lesson name (not "NODE_01")
 * and gives each its OWN screenshot — so clicking a lesson shows that lesson,
 * not the whole screen. Left null on uncaptured course screens (no effect).
 */
fun LazyListScope.hexLessonPath(
    modules: List<HexModuleItem>,
    completedLessons: Set<String>,
    currentLessonId: String?,
    accent: Color,
    onLessonClick: (String) -> Unit,
    idPrefix: String? = null,
) {
    modules.forEachIndexed { mi, module ->
        val doneInModule = module.lessons.count { it.id in completedLessons }

        item(key = "hexmod_${module.id}") {
            HexModuleHeader(
                mi + 1, module.title, doneInModule, module.lessons.size, accent,
                modifier = portalTag(idPrefix, "MODULE.${stableSegment(module.id)}", module.title),
            )
        }

        module.lessons.forEachIndexed { i, lesson ->
            val state = when {
                lesson.id in completedLessons -> HexState.COMPLETED
                lesson.id == currentLessonId  -> HexState.CURRENT
                else                          -> HexState.LOCKED
            }
            val thisX = HEX_WEAVE[i % HEX_WEAVE.size]
            val prevX = if (i == 0) null else HEX_WEAVE[(i - 1) % HEX_WEAVE.size]
            val nextX = if (i == module.lessons.lastIndex) HEX_BOSS_X
                        else HEX_WEAVE[(i + 1) % HEX_WEAVE.size]
            val prevDone = i > 0 && module.lessons[i - 1].id in completedLessons

            item(key = "hex_${lesson.id}") {
                HexLessonNode(
                    title = lesson.title,
                    type = lesson.type,
                    durationMin = lesson.durationMin,
                    state = state,
                    accent = accent,
                    xFraction = thisX,
                    prevXFraction = prevX,
                    nextXFraction = nextX,
                    prevDone = prevDone,
                    onClick = { if (state != HexState.LOCKED) onLessonClick(lesson.id) },
                    modifier = portalTag(idPrefix, "LESSON.${stableSegment(lesson.id)}", lesson.title),
                )
            }
        }

        if (module.lessons.isNotEmpty()) {
            item(key = "hexboss_${module.id}") {
                HexModuleBoss(
                    accent = accent,
                    prevXFraction = HEX_WEAVE[module.lessons.lastIndex % HEX_WEAVE.size],
                    prevDone = doneInModule == module.lessons.size,
                    modifier = portalTag(idPrefix, "MODULE.${stableSegment(module.id)}.BOSS", "${module.title} — Module Boss"),
                )
            }
        }
    }
}

/**
 * When [idPrefix] is set, returns a capture tag: a stable ID ("<prefix>.<suffix>")
 * plus an accessible [name] (the module/lesson title) so the portal shows the
 * real name and its own screenshot. Returns [Modifier] (no-op) otherwise.
 * Semantics-only — zero visual effect, ships harmlessly in the app.
 */
private fun portalTag(idPrefix: String?, suffix: String, name: String): Modifier =
    if (idPrefix == null) Modifier
    else Modifier.stableId("$idPrefix.$suffix").semantics { contentDescription = name }

/**
 * Normalises an id to the SAME stable-segment form the portal scanner uses
 * (`common.stable_segment`: upper-case, non-alphanumerics → "_", trimmed), so a
 * tagged module/lesson's captured ID matches its registry ID exactly — e.g.
 * "pentest_intro" → "PENTEST_INTRO" → `COURSE.PENTEST.MODULE.PENTEST_INTRO`.
 */
private val NON_ALNUM = Regex("[^A-Z0-9]+")
private fun stableSegment(raw: String): String =
    raw.uppercase().replace(NON_ALNUM, "_").trim('_')

@Composable
private fun HexModuleHeader(
    number: Int, title: String, done: Int, total: Int, accent: Color,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth().padding(top = 24.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(11.dp),
    ) {
        Box(
            Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(Brush.linearGradient(listOf(accent, lerp(accent, Color.White, 0.45f)))),
            contentAlignment = Alignment.Center,
        ) {
            Text("$number", color = Color(0xFF06160C), fontWeight = FontWeight.ExtraBold, fontSize = 15.sp)
        }
        Text(
            title.uppercase(),
            color = accent, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.6.sp, maxLines = 2, overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Box(
            Modifier
                .clip(RoundedCornerShape(99.dp))
                .background(accent.copy(alpha = 0.16f))
                .padding(horizontal = 11.dp, vertical = 3.dp),
        ) {
            Text("$done / $total ★", color = accent, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun HexLessonNode(
    title: String,
    type: String,
    durationMin: Int,
    state: HexState,
    accent: Color,
    xFraction: Float,
    prevXFraction: Float?,
    nextXFraction: Float?,
    prevDone: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isCurrent = state == HexState.CURRENT
    val thisDone = state == HexState.COMPLETED
    val locked = state == HexState.LOCKED
    val meta = typeMeta(type)
    val xp = 20 + durationMin * 5

    val hexW = 104.dp
    val hexH = 116.dp
    val hexCenterY = 76.dp

    val infinite = rememberInfiniteTransition(label = "hexpulse")
    val pulseScale by infinite.animateFloat(
        1f, if (isCurrent) 1.18f else 1f,
        infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "s",
    )
    val pulseAlpha by infinite.animateFloat(
        if (isCurrent) 0.35f else 0f, 0f,
        infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "a",
    )

    val onLeft = xFraction >= 0.45f

    BoxWithConstraints(modifier = modifier.fillMaxWidth().height(150.dp)) {
        val centerX = maxWidth * xFraction

        Canvas(Modifier.fillMaxSize()) {
            val cx = size.width * xFraction
            val cy = hexCenterY.toPx()
            fun seg(fromX: Float, fromY: Float, toX: Float, toY: Float, done: Boolean) {
                val path = Path().apply {
                    moveTo(fromX, fromY)
                    val my = (fromY + toY) / 2f
                    cubicTo(fromX, my, toX, my, toX, toY)
                }
                if (done) {
                    drawPath(path, accent.copy(alpha = 0.30f), style = Stroke(16.dp.toPx(), cap = StrokeCap.Round))
                    drawPath(path, accent, style = Stroke(7.dp.toPx(), cap = StrokeCap.Round))
                } else {
                    drawPath(
                        path, TRAIL_LOCKED,
                        style = Stroke(
                            6.dp.toPx(), cap = StrokeCap.Round,
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 13.dp.toPx())),
                        ),
                    )
                }
            }
            prevXFraction?.let { pX -> seg(size.width * ((pX + xFraction) / 2f), 0f, cx, cy, prevDone) }
            nextXFraction?.let { nX -> seg(cx, cy, size.width * ((xFraction + nX) / 2f), size.height, thisDone) }
        }

        if (isCurrent) {
            Box(
                Modifier
                    .offset(x = centerX - (hexW + 28.dp) / 2, y = hexCenterY - (hexH + 28.dp) / 2)
                    .size(hexW + 28.dp, hexH + 28.dp)
                    .scale(pulseScale)
                    .clip(HexShape)
                    .background(accent.copy(alpha = pulseAlpha)),
            )
        }

        val edgeBrush = if (locked)
            Brush.verticalGradient(listOf(Color(0xFF33415E), Color(0xFF1C2740)))
        else
            Brush.verticalGradient(listOf(accent, lerp(accent, Color.Black, 0.45f)))
        val innerColor = when {
            isCurrent -> lerp(accent, Color(0xFF0A0E1A), 0.80f)
            thisDone  -> lerp(accent, Color(0xFF0A0E1A), 0.72f)
            else      -> Color(0xFF121A2B)
        }
        Box(
            Modifier
                .offset(x = centerX - hexW / 2, y = hexCenterY - hexH / 2)
                .size(hexW, hexH)
                .clip(HexShape)
                .background(edgeBrush)
                .then(if (!locked) Modifier.clickable(onClick = onClick) else Modifier),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier.padding(3.dp).fillMaxSize().clip(HexShape).background(innerColor),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = when (state) {
                            HexState.COMPLETED -> "✓"
                            HexState.CURRENT   -> "▶"
                            HexState.LOCKED    -> "🔒"
                        },
                        fontSize = 30.sp,
                        color = if (locked) Color(0xFF7E8FB0) else Color.White,
                    )
                    Text(
                        "${meta.emoji} ${meta.label}", fontSize = 9.sp, fontWeight = FontWeight.Bold,
                        color = if (locked) Color(0xFF7E8FB0) else accent,
                    )
                }
            }
        }

        Box(
            Modifier
                .offset(x = centerX - 26.dp, y = hexCenterY - hexH / 2 - 6.dp)
                .clip(RoundedCornerShape(99.dp))
                .background(
                    if (locked) Brush.horizontalGradient(listOf(Color(0xFF2C3850), Color(0xFF2C3850)))
                    else Brush.horizontalGradient(listOf(Color(0xFFFFE600), Color(0xFFFFB300))),
                )
                .padding(horizontal = 8.dp, vertical = 2.dp),
        ) {
            Text(
                "+$xp XP", fontSize = 8.sp, fontWeight = FontWeight.Bold,
                color = if (locked) Color(0xFF7E8FB0) else Color(0xFF06160C),
            )
        }

        val labelW = 120.dp
        val labelX = if (onLeft) centerX - hexW / 2 - 8.dp - labelW else centerX + hexW / 2 + 8.dp
        Column(
            modifier = Modifier.offset(x = labelX, y = hexCenterY - 24.dp).width(labelW),
            horizontalAlignment = if (onLeft) Alignment.End else Alignment.Start,
        ) {
            Text(
                title,
                color = when (state) {
                    HexState.CURRENT -> accent
                    HexState.LOCKED  -> Color(0xFF67748D)
                    else             -> Color.White
                },
                fontSize = 13.sp, fontWeight = FontWeight.Bold, lineHeight = 16.sp,
                maxLines = 2, overflow = TextOverflow.Ellipsis,
                textAlign = if (onLeft) TextAlign.End else TextAlign.Start,
            )
            Spacer(Modifier.height(4.dp))
            Text("⏱ ${durationMin}m", color = Color(0xFF8FA3C4), fontSize = 10.sp)
            if (isCurrent) {
                Spacer(Modifier.height(8.dp))
                Box(
                    Modifier
                        .clip(RoundedCornerShape(99.dp))
                        .background(Brush.horizontalGradient(listOf(accent, lerp(accent, Color.White, 0.45f))))
                        .clickable(onClick = onClick)
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                ) {
                    Text(
                        "CONTINUE ▶", fontSize = 9.sp, fontWeight = FontWeight.Bold,
                        letterSpacing = 0.7.sp, color = Color(0xFF06160C),
                    )
                }
            }
        }
    }
}

@Composable
private fun HexModuleBoss(
    accent: Color, prevXFraction: Float, prevDone: Boolean,
    modifier: Modifier = Modifier,
) {
    val gold = Color(0xFFFFD700)
    val hexW = 112.dp
    val hexH = 124.dp
    val hexCenterY = 70.dp
    BoxWithConstraints(modifier = modifier.fillMaxWidth().height(172.dp)) {
        val centerX = maxWidth * HEX_BOSS_X
        Canvas(Modifier.fillMaxSize()) {
            val cx = size.width * HEX_BOSS_X
            val cy = hexCenterY.toPx()
            val bx = size.width * ((prevXFraction + HEX_BOSS_X) / 2f)
            val path = Path().apply {
                moveTo(bx, 0f)
                val my = cy / 2f
                cubicTo(bx, my, cx, my, cx, cy)
            }
            if (prevDone) {
                drawPath(path, accent.copy(alpha = 0.30f), style = Stroke(16.dp.toPx(), cap = StrokeCap.Round))
                drawPath(path, accent, style = Stroke(7.dp.toPx(), cap = StrokeCap.Round))
            } else {
                drawPath(
                    path, TRAIL_LOCKED,
                    style = Stroke(
                        6.dp.toPx(), cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(2.dp.toPx(), 13.dp.toPx())),
                    ),
                )
            }
        }
        Column(
            modifier = Modifier.offset(x = centerX - hexW / 2, y = hexCenterY - hexH / 2),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                Modifier
                    .size(hexW, hexH)
                    .clip(HexShape)
                    .background(Brush.verticalGradient(listOf(Color(0xFFFFE066), Color(0xFFB8860B)))),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier.padding(4.dp).fillMaxSize().clip(HexShape)
                        .background(Brush.radialGradient(listOf(Color(0xFF2A230A), Color(0xFF0A0E1A)))),
                    contentAlignment = Alignment.Center,
                ) {
                    Text("🏆", fontSize = 40.sp)
                }
            }
            Spacer(Modifier.height(6.dp))
            Text(
                "MODULE BOSS", color = gold, fontSize = 10.sp,
                fontWeight = FontWeight.Bold, letterSpacing = 1.5.sp,
            )
        }
    }
}
