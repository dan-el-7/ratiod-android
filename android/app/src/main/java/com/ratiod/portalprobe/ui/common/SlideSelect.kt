package com.ratiod.portalprobe.ui.common

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import kotlin.math.abs

/**
 * A row of [count] items you can tap, or press and slide across: once the finger moves
 * sideways past touch slop the row claims the drag, [onSlide] fires for the item under the
 * finger and again each time it reaches another one (with a tick), and [onScrub] gets the
 * finger's x. A mostly vertical drag is left alone so scrolling and drag-to-hide still work.
 *
 * [indexAt] maps an x in the row to an item; by default the row is split evenly.
 * [onHover] gets the item being pressed or slid over, and null when the finger lifts.
 */
fun Modifier.slideSelect(
    count: Int,
    onTap: (Int) -> Unit,
    onSlide: (Int) -> Unit,
    onScrub: (x: Float) -> Unit = {},
    onSlideEnd: (Int) -> Unit = {},
    onHover: (Int?) -> Unit = {},
    indexAt: ((x: Float, width: Int) -> Int)? = null,
): Modifier = composed {
    val tap by rememberUpdatedState(onTap)
    val slide by rememberUpdatedState(onSlide)
    val scrub by rememberUpdatedState(onScrub)
    val end by rememberUpdatedState(onSlideEnd)
    val hover by rememberUpdatedState(onHover)
    val at by rememberUpdatedState(indexAt)
    pointerInput(count) {
        fun index(x: Float): Int =
            (at?.invoke(x, size.width) ?: (x / size.width * count).toInt()).coerceIn(0, count - 1)
        awaitEachGesture {
            val down = awaitFirstDown()
            val slop = viewConfiguration.touchSlop
            var moved = Offset.Zero
            var sliding = false
            var over = index(down.position.x)
            hover(over)
            try {
                while (true) {
                    val ch = awaitPointerEvent().changes.firstOrNull { it.id == down.id } ?: break
                    if (!ch.pressed) {
                        if (sliding) end(over)
                        else if (!ch.isConsumed) tap(index(ch.position.x))
                        break
                    }
                    if (!sliding) {
                        moved += ch.positionChange()
                        if (abs(moved.y) > slop && abs(moved.y) > abs(moved.x)) break
                        if (abs(moved.x) > slop) { sliding = true; Haptics.selection(); slide(over) }
                    }
                    if (sliding) {
                        ch.consume()
                        scrub(ch.position.x)
                        val i = index(ch.position.x)
                        if (i != over) { over = i; hover(i); Haptics.selection(); slide(i) }
                    }
                }
            } finally {
                hover(null)
            }
        }
    }
}
