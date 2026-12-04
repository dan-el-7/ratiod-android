package com.ratiod.portalprobe.ui.common

import androidx.activity.BackEventCompat
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import kotlin.coroutines.cancellation.CancellationException

/** Live state of a system back gesture over an overlay: 0 = idle, 1 = fully dragged. */
class BackPreview internal constructor() {
    internal val anim = Animatable(0f)
    val progress: Float get() = anim.value
    var edgeLeft by mutableStateOf(true)
        internal set
}

/**
 * Predictive back for an overlay: follows the gesture with [BackPreview.progress], calls
 * [onBack] on release, and springs back if cancelled. The preview transform stays applied
 * while the overlay's own exit animation runs, and resets the next time it opens.
 */
@Composable
fun rememberPredictiveBack(enabled: Boolean, onBack: () -> Unit): BackPreview {
    val s = remember { BackPreview() }
    val scope = rememberCoroutineScope()
    LaunchedEffect(enabled) { if (enabled) s.anim.snapTo(0f) }
    PredictiveBackHandler(enabled) { events ->
        try {
            events.collect { e ->
                s.edgeLeft = e.swipeEdge == BackEventCompat.EDGE_LEFT
                s.anim.snapTo(e.progress)
            }
            Haptics.light()
            // Some OEM gesture stacks (ColorOS) report no progress mid-swipe: play the preview on release.
            if (s.anim.value < 0.05f) s.anim.animateTo(1f, tween(200, easing = androidx.compose.animation.core.EaseOut))
            onBack()
        } catch (e: CancellationException) {
            scope.launch { s.anim.animateTo(0f, tween(200)) }
            throw e
        }
    }
    return s
}

/** The same shrink-and-shift the tab-to-home gesture uses, with corners rounding in. */
fun Modifier.backPreview(s: BackPreview): Modifier = this.graphicsLayer {
    val p = s.progress
    if (p > 0f) {
        val sc = 1f - 0.1f * p
        scaleX = sc; scaleY = sc
        translationX = (if (s.edgeLeft) 1 else -1) * size.width * 0.08f * p
        shape = RoundedCornerShape((32 * p).dp)
        clip = true
    }
}
