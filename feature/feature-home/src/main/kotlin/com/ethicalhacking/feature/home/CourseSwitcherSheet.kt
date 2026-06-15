package com.ethicalhacking.feature.home

import android.graphics.BlurMaskFilter
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ethicalhacking.core.navigation.CourseEntry
import com.ethicalhacking.core.ui.semantics.opensId
import com.ethicalhacking.core.ui.semantics.stableId

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CourseSwitcherSheet(
    courses: List<CourseEntry>,
    activeCourseId: String,
    onSelect: (CourseEntry) -> Unit,
    onDismiss: () -> Unit,
    progressById: Map<String, Float> = emptyMap(),
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color(0xFF111827),
        tonalElevation = 0.dp,
    ) {
        CourseSwitcherSheetContent(courses, activeCourseId, onSelect, progressById = progressById)
    }
}

/**
 * The bottom-sheet's content (the zigzag course path), extracted so it can be
 * rendered and captured outside the ModalBottomSheet overlay. Tagged
 * "HOME.TOPBAR.COURSE_SWITCHER.SHEET" — this is what opens when you tap the
 * course switcher in the top bar; each glowing card drills into a course.
 *
 * Design: cards alternate left/right down the sheet (zigzag), each with a neon
 * glow in its course accent; a dotted path in the NEXT course's accent links
 * consecutive cards. The active course glows strongest and carries an ACTIVE pill.
 */
@Composable
fun CourseSwitcherSheetContent(
    courses: List<CourseEntry>,
    activeCourseId: String,
    onSelect: (CourseEntry) -> Unit,
    modifier: Modifier = Modifier,
    progressById: Map<String, Float> = emptyMap(),
    // Production caps the scroll so the bottom sheet stays a reasonable size; the
    // portal capture test passes a large value so every card renders unclipped and
    // gets its real screenshot (a clipped card would fall back to the HTML mock).
    contentMaxHeight: Dp = 720.dp,
) {
    Column(modifier = modifier.fillMaxWidth().stableId("HOME.TOPBAR.COURSE_SWITCHER.SHEET")) {
        Text(
            text = "Switch Course",
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
        )
        Spacer(Modifier.height(8.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = contentMaxHeight)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp),
        ) {
            courses.forEachIndexed { index, course ->
                val onLeft = index % 2 == 0
                val courseKey = course.id.uppercase()
                Box(Modifier.fillMaxWidth()) {
                    ZigzagCourseCard(
                        course = course,
                        isActive = course.id == activeCourseId,
                        progress = progressById[course.id],
                        onClick = { onSelect(course) },
                        modifier = Modifier
                            .fillMaxWidth(0.72f)
                            .align(if (onLeft) Alignment.CenterStart else Alignment.CenterEnd)
                            // Each card is a named UI node that OPENS the canonical
                            // course content node (COURSE.X) — not a course identity
                            // itself. This wires the switcher into the course tree so
                            // the card is never a dead end, while the course keeps its
                            // single permanent ID (COURSE.PENTEST, …).
                            .stableId("HOME.TOPBAR.COURSE_SWITCHER.SHEET.CARD.$courseKey")
                            .opensId("COURSE.$courseKey"),
                    )
                }
                if (index < courses.lastIndex) {
                    ZigzagConnector(
                        color = Color(courses[index + 1].color),
                        leftToRight = onLeft,
                    )
                }
            }
        }
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun ZigzagCourseCard(
    course: CourseEntry,
    isActive: Boolean,
    progress: Float?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = Color(course.color)
    val shape = RoundedCornerShape(20.dp)
    Column(
        modifier = modifier
            .neonGlow(
                color = accent,
                blur = if (isActive) 26.dp else 13.dp,
                cornerRadius = 20.dp,
                alpha = if (isActive) 0.55f else 0.28f,
                spread = if (isActive) 3.dp else 1.dp,
            )
            .background(if (isActive) accent.copy(alpha = 0.10f) else Color(0xFF0A0E1A), shape)
            .border(if (isActive) 2.dp else 1.dp, accent, shape)
            .clip(shape)
            .clickable { onClick() }
            .padding(13.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(accent.copy(alpha = 0.18f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(course.icon, fontSize = 21.sp)
            }
            Spacer(Modifier.width(11.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    text = course.title,
                    color = if (isActive) accent else Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    lineHeight = 16.sp,
                    maxLines = 2,
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val detail = progress?.let { "${(it * 100).toInt()}% complete" } ?: course.subtitle
                    if (detail.isNotBlank()) {
                        Text(detail, color = Color(0xFF8FA3C4), fontSize = 10.sp, maxLines = 1)
                    }
                    if (isActive) {
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = "ACTIVE",
                            color = Color(0xFF06160C),
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.sp,
                            modifier = Modifier
                                .background(accent, RoundedCornerShape(99.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }
        }
        if (progress != null) {
            Spacer(Modifier.height(9.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .background(Color(0xFF1F2A44), RoundedCornerShape(3.dp)),
            ) {
                if (progress > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(progress.coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .neonGlow(accent, blur = 6.dp, cornerRadius = 3.dp, alpha = 0.6f)
                            .background(accent, RoundedCornerShape(3.dp)),
                    )
                }
            }
        }
    }
}

/** The dotted S-curve linking one zigzag card to the next, in the next course's accent. */
@Composable
private fun ZigzagConnector(color: Color, leftToRight: Boolean) {
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(32.dp),
    ) {
        val xLeft = size.width * 0.36f
        val xRight = size.width * 0.64f
        val x1 = if (leftToRight) xLeft else xRight
        val x2 = if (leftToRight) xRight else xLeft
        val path = Path().apply {
            moveTo(x1, 2.dp.toPx())
            cubicTo(x1, size.height * 0.85f, x2, size.height * 0.15f, x2, size.height - 2.dp.toPx())
        }
        drawPath(
            path = path,
            color = color.copy(alpha = 0.85f),
            style = Stroke(
                width = 3.dp.toPx(),
                cap = StrokeCap.Round,
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(1.dp.toPx(), 8.dp.toPx())),
            ),
        )
    }
}

/** Soft neon halo behind a rounded box, drawn with a blurred accent-colored rect. */
private fun Modifier.neonGlow(
    color: Color,
    blur: Dp,
    cornerRadius: Dp,
    alpha: Float,
    spread: Dp = 0.dp,
): Modifier = drawBehind {
    drawIntoCanvas { canvas ->
        val paint = Paint()
        val frameworkPaint = paint.asFrameworkPaint()
        frameworkPaint.color = color.copy(alpha = alpha).toArgb()
        frameworkPaint.maskFilter = BlurMaskFilter(blur.toPx(), BlurMaskFilter.Blur.NORMAL)
        val s = spread.toPx()
        canvas.nativeCanvas.drawRoundRect(
            -s,
            -s,
            size.width + s,
            size.height + s,
            cornerRadius.toPx(),
            cornerRadius.toPx(),
            frameworkPaint,
        )
    }
}
