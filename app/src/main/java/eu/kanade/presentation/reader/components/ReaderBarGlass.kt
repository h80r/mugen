package eu.kanade.presentation.reader.components

import android.graphics.RenderEffect
import android.graphics.RenderNode
import android.graphics.Shader
import android.os.Build
import android.view.View
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.addOutline
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeInput
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.blur.HazeBlurStyle
import dev.chrisbanes.haze.blur.HazeColorEffect
import dev.chrisbanes.haze.blur.hazeBlur
import eu.kanade.presentation.util.rememberSupportsBlurBehind
import kotlin.math.roundToInt

/** The native view that draws the manga pages, for [blurredReaderPages]. Null outside the manga reader. */
internal val LocalReaderPagesView = staticCompositionLocalOf<View?> { null }

/** Whether the manga reader bars can blur the pages behind them. */
@Composable
internal fun rememberReaderPagesBlurAvailable(): Boolean =
    LocalReaderPagesView.current != null && rememberSupportsBlurBehind()

/** Reader bar color: translucent over blurred content, opaque where there is no blur. */
internal fun readerBarColor(color: Color, blurAvailable: Boolean): Color =
    color.copy(alpha = if (blurAvailable) READER_BAR_GLASS_ALPHA else 1f)

/** Surface of the novel reader bars, blurring the chapter text captured by [hazeState]. */
@Composable
internal fun Modifier.novelReaderBarSurface(hazeState: HazeState, color: Color, shape: Shape): Modifier {
    if (!rememberSupportsBlurBehind()) return background(readerBarColor(color, blurAvailable = false), shape)
    val style = HazeBlurStyle {
        backgroundColor(color)
        colorEffects(listOf(HazeColorEffect.tint(readerBarColor(color, blurAvailable = true))))
        blurRadius(READER_BAR_BLUR_RADIUS)
    }
    return clip(shape).hazeBlur(input = HazeInput.Sources(hazeState), style = style)
}

/**
 * Draws the manga pages behind this element, blurred and clipped to [shape].
 *
 * Haze cannot capture the pages because they are native views. Drawing their view into a [RenderNode] only
 * references what they already drew, so the strip follows scrolling and page turns without redrawing them.
 *
 * @param diameter draws in a centered square of this size, for buttons whose touch target is larger.
 */
@Composable
internal fun Modifier.blurredReaderPages(shape: Shape, diameter: Dp? = null): Modifier {
    val pages = LocalReaderPagesView.current
    if (pages == null || !rememberSupportsBlurBehind() || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return this

    val node = remember { RenderNode("ReaderBarBlur") }
    DisposableEffect(node) { onDispose { node.discardDisplayList() } }
    var origin by remember { mutableStateOf(Offset.Zero) }
    return this
        .onGloballyPositioned { origin = it.positionInWindow() }
        .drawBehind {
            val area = diameter?.toPx()?.let { Size(it, it) } ?: size
            drawBlurredPages(node, pages, origin, shape, area)
        }
}

@RequiresApi(Build.VERSION_CODES.S)
private fun DrawScope.drawBlurredPages(node: RenderNode, pages: View, origin: Offset, shape: Shape, area: Size) {
    val width = area.width.roundToInt()
    val height = area.height.roundToInt()
    if (width <= 0 || height <= 0) return

    val left = (size.width - area.width) / 2f
    val top = (size.height - area.height) / 2f
    val pagesOrigin = IntArray(2).also(pages::getLocationInWindow)
    val radius = READER_BAR_BLUR_RADIUS.toPx()
    node.setPosition(0, 0, width, height)
    node.setRenderEffect(RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP))
    val recording = node.beginRecording(width, height)
    try {
        recording.translate(pagesOrigin[0] - origin.x - left, pagesOrigin[1] - origin.y - top)
        pages.draw(recording)
    } finally {
        node.endRecording()
    }

    translate(left, top) {
        clipPath(Path().apply { addOutline(shape.createOutline(area, layoutDirection, this@drawBlurredPages)) }) {
            drawIntoCanvas { canvas ->
                val native = canvas.nativeCanvas
                if (native.isHardwareAccelerated) native.drawRenderNode(node)
            }
        }
    }
}

private const val READER_BAR_GLASS_ALPHA = 0.55f
private val READER_BAR_BLUR_RADIUS = 12.dp
