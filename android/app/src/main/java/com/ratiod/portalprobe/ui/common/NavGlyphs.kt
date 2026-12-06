package com.ratiod.portalprobe.ui.common

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * The nav pill's icons, drawn for the minimalist style rather than taken from Lucide: one
 * 24-unit grid, a single stroke weight, 3-unit corner radii, round caps and joins.
 *
 * Each glyph is a [body] plus [cuts]. At rest the body is an outline and the cuts are drawn
 * as lines inside it. When the tab is active the body fills in solid and the cuts become
 * real holes through it (the glass behind shows through), so active vs. idle reads as
 * filled vs. outline, not just a colour change.
 */
class NavGlyph(body: List<String>, cuts: List<String>) {
    val body: List<Path> = body.map { PathParser().parsePathString(it).toPath() }
    val cuts: List<Path> = cuts.map { PathParser().parsePathString(it).toPath() }
}

object NavGlyphs {
    /** Marks: three rising bars, a grade going up. Full-round capsules, spaced so they never touch. */
    val Marks = NavGlyph(
        body = listOf(
            "M4.5 14.5a1.5 1.5 0 0 1 3 0v4a1.5 1.5 0 0 1-3 0z",
            "M10.5 10a1.5 1.5 0 0 1 3 0v8.5a1.5 1.5 0 0 1-3 0z",
            "M16.5 5.5a1.5 1.5 0 0 1 3 0v13a1.5 1.5 0 0 1-3 0z",
        ),
        cuts = emptyList(),
    )

    /** Attendance: a tick in a circle, present. */
    val Attendance = NavGlyph(
        body = listOf("M12 3.75a8.25 8.25 0 1 1 0 16.5a8.25 8.25 0 1 1 0-16.5z"),
        cuts = listOf("M8.5 12.25l2.5 2.5l4.75-5"),
    )

    /** Home: a soft-roofed house with an arched door. */
    val Home = NavGlyph(
        body = listOf("M4 10.4a2 2 0 0 1 .72-1.54l6-5a2 2 0 0 1 2.56 0l6 5A2 2 0 0 1 20 10.4V18a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2z"),
        cuts = listOf("M10 20v-3.5a2 2 0 0 1 4 0V20"),
    )

    /** Timetable: a card with two lines of schedule, the second shorter. */
    val Timetable = NavGlyph(
        body = listOf("M4 7a3 3 0 0 1 3-3h10a3 3 0 0 1 3 3v10a3 3 0 0 1-3 3H7a3 3 0 0 1-3-3z"),
        cuts = listOf("M8 10h8", "M8 14h4.5"),
    )

    /** Calendar: a page with binding rings, a header rule and one marked day. */
    val Calendar = NavGlyph(
        body = listOf(
            "M4 8a3 3 0 0 1 3-3h10a3 3 0 0 1 3 3v9a3 3 0 0 1-3 3H7a3 3 0 0 1-3-3z",
            "M8.5 3v3.5", "M15.5 3v3.5",
        ),
        cuts = listOf("M4.5 10h15", "M15.5 15.5h.01"),
    )
}

/**
 * Draws a [NavGlyph] in [tint]; [filled] animates it between outline and solid-with-holes.
 * The glyph renders on its own offscreen layer so the cuts can punch through it.
 */
@Composable
fun NavGlyphIcon(glyph: NavGlyph, tint: Color, filled: Boolean, modifier: Modifier = Modifier, size: Dp = 22.dp, strokeWidth: Float = 1.8f) {
    val f by animateFloatAsState(if (filled) 1f else 0f, tween(220), label = "glyph")
    val stroke = remember(strokeWidth) { Stroke(strokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round) }
    // the round-capped dot in Calendar needs a heavier stroke to read as a dot
    val cut = remember(strokeWidth) { Stroke(strokeWidth * 1.15f, cap = StrokeCap.Round, join = StrokeJoin.Round) }
    Canvas(modifier.size(size).graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }) {
        val s = this.size.minDimension / 24f
        scale(s, s, pivot = androidx.compose.ui.geometry.Offset.Zero) {
            glyph.body.forEach { drawPath(it, tint, style = stroke) }
            if (f > 0f) {
                glyph.body.forEach { drawPath(it, tint.copy(alpha = tint.alpha * f), style = Fill) }
                glyph.cuts.forEach { drawPath(it, Color.Black.copy(alpha = f), style = cut, blendMode = BlendMode.DstOut) }
            }
            if (f < 1f) glyph.cuts.forEach { drawPath(it, tint.copy(alpha = tint.alpha * (1f - f)), style = stroke) }
        }
    }
}
