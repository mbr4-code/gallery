package dev.kanorin.gallery.ui.viewer

import androidx.compose.foundation.pager.PagerState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import dev.kanorin.gallery.settings.ViewerTransition
import kotlin.math.abs

/**
 * Applies a GPU-accelerated swipe transition directly inside `graphicsLayer` so paging runs
 * at full 60/120 fps without triggering recomposition on drag frames.
 */
internal fun Modifier.viewerPageTransition(
    pager: PagerState,
    page: Int,
    transition: ViewerTransition,
): Modifier = graphicsLayer {
    val pageOffset = ((pager.currentPage - page) + pager.currentPageOffsetFraction).coerceIn(-1f, 1f)
    val absOffset = abs(pageOffset)

    when (transition) {
        ViewerTransition.SLIDE -> {
            alpha = 1f
            scaleX = 1f
            scaleY = 1f
            rotationY = 0f
            translationX = 0f
        }

        ViewerTransition.FADE -> {
            val scale = 0.92f + (1f - absOffset) * 0.08f
            alpha = (1f - absOffset).coerceIn(0f, 1f)
            scaleX = scale
            scaleY = scale
            translationX = pageOffset * size.width * 0.65f
            rotationY = 0f
        }

        ViewerTransition.DEPTH -> {
            if (pageOffset <= 0f) {
                // Current/incoming page sliding in cleanly from the right.
                alpha = 1f
                scaleX = 1f
                scaleY = 1f
                translationX = 0f
            } else {
                // Outgoing page recedes gently in depth and fades slightly.
                val scale = 0.84f + (1f - pageOffset) * 0.16f
                alpha = (1f - pageOffset * 0.72f).coerceIn(0f, 1f)
                scaleX = scale
                scaleY = scale
                translationX = pageOffset * size.width * 0.35f
            }
            rotationY = 0f
        }

        ViewerTransition.CUBE -> {
            cameraDistance = 16f * density
            transformOrigin = TransformOrigin(if (pageOffset < 0f) 0f else 1f, 0.5f)
            rotationY = pageOffset * -68f
            alpha = (1f - absOffset * 0.35f).coerceIn(0.4f, 1f)
            scaleX = 1f
            scaleY = 1f
            translationX = 0f
        }

        ViewerTransition.PARALLAX -> {
            val scale = 0.94f + (1f - absOffset) * 0.06f
            translationX = -pageOffset * size.width * 0.42f
            scaleX = scale
            scaleY = scale
            alpha = (1f - absOffset * 0.25f).coerceIn(0.6f, 1f)
            rotationY = 0f
        }

        ViewerTransition.STACK -> {
            if (pageOffset < 0f) {
                // Incoming page waits behind the current card, slightly scaled down.
                val scale = 0.88f + (1f - absOffset) * 0.12f
                translationX = pageOffset * size.width
                scaleX = scale
                scaleY = scale
                alpha = (0.55f + (1f - absOffset) * 0.45f).coerceIn(0f, 1f)
            } else {
                // Current card peels cleanly off the top.
                translationX = 0f
                scaleX = 1f
                scaleY = 1f
                alpha = 1f
            }
            rotationY = 0f
        }
    }
}
