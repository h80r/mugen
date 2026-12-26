package eu.kanade.presentation.util

import android.graphics.RenderEffect
import android.graphics.Shader
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.view.View
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import eu.kanade.presentation.reader.settings.auroraRimColor
import eu.kanade.presentation.theme.AuroraColors
import eu.kanade.presentation.theme.AuroraTheme
import eu.kanade.presentation.theme.rememberLiveBackdropBlurEnabled
import java.util.WeakHashMap
import kotlin.math.roundToInt
import android.graphics.Color as AndroidColor

/**
 * Whether panels and dialogs can blur the screen behind them. Same policy as the in-app backdrop blur,
 * because [BlurWindowBehind] does not need the device's cross-window blur support.
 */
@Composable
fun rememberSupportsBlurBehind(isEInk: Boolean = AuroraTheme.colors.isEInk): Boolean =
    rememberLiveBackdropBlurEnabled(isEInk)

/**
 * Blurs the content of the window that hosts [host] while this composable is in the composition.
 *
 * Works without the device's cross-window blur support: the blur is a [RenderEffect] on the root view of
 * the window underneath, not a system effect. Read [host] from [LocalView] *outside* the `Dialog`, where it
 * still belongs to the window underneath (the activity, or another dialog).
 *
 * @param reveal how far the panel is open, from 0 (closed, sharp) to 1 (open, fully blurred).
 */
@Composable
internal fun BlurWindowBehind(host: View, enabled: Boolean, reveal: () -> Float) {
    if (!enabled || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return

    val currentReveal by rememberUpdatedState(reveal)
    val maxRadiusPx = with(LocalDensity.current) { WINDOW_BLUR_RADIUS.toPx() }
    val panel = remember { Any() }

    DisposableEffect(host) {
        val root = host.rootView
        onDispose { windowBlurs.close(root, panel) }
    }
    LaunchedEffect(host, maxRadiusPx) {
        val root = host.rootView
        snapshotFlow { (currentReveal().coerceIn(0f, 1f) * WINDOW_BLUR_STEPS).roundToInt() }
            .collect { step -> windowBlurs.update(root, panel, maxRadiusPx * step / WINDOW_BLUR_STEPS) }
    }
}

/** [BlurWindowBehind] for centered dialogs, which have no drag to follow: fades the blur in. */
@Composable
internal fun BlurWindowBehindDialog(host: View, enabled: Boolean) {
    val reveal = remember { Animatable(0f) }
    LaunchedEffect(Unit) { reveal.animateTo(1f, tween(WINDOW_BLUR_FADE_MS)) }
    BlurWindowBehind(host = host, enabled = enabled, reveal = { reveal.value })
}

/**
 * Blur and dim behind a bottom sheet, following how far it is open. Call inside the sheet's content.
 * Without blur the sheet's own scrim does the dimming, so the window is left alone.
 */
@Composable
internal fun AuroraSheetWindowFx(host: View, enabled: Boolean, reveal: () -> Float) {
    val window = (LocalView.current.parent as? DialogWindowProvider)?.window
    val currentReveal by rememberUpdatedState(reveal)

    LaunchedEffect(window, enabled) {
        if (window == null || !enabled) return@LaunchedEffect
        window.setBackgroundDrawable(ColorDrawable(AndroidColor.TRANSPARENT))
        snapshotFlow { (sheetGlass(currentReveal()) * WINDOW_BLUR_STEPS).roundToInt() }
            .collect { step -> window.setDimAmount(AURORA_PANEL_BLUR_DIM * step / WINDOW_BLUR_STEPS) }
    }
    BlurWindowBehind(host = host, enabled = enabled, reveal = { sheetGlass(currentReveal()) })
}

/** Keeps the effects off for the first part of the travel, while the sheet is still mostly off-screen. */
private fun sheetGlass(reveal: Float): Float = ((reveal - 0.18f) / 0.82f).coerceIn(0f, 1f)

/**
 * Tracks which open panels blur each window, so closing one keeps the blur another still needs.
 * The strongest request wins, and [apply] only runs when the result for a window changes.
 */
internal class WindowBlurRequests<W : Any>(private val apply: (window: W, radius: Float) -> Unit) {
    private val requests = WeakHashMap<W, MutableMap<Any, Float>>()

    fun update(window: W, panel: Any, radius: Float) = change(window) { it[panel] = radius }

    fun close(window: W, panel: Any) = change(window) { it.remove(panel) }

    private fun change(window: W, block: (MutableMap<Any, Float>) -> Unit) {
        val panels = requests.getOrPut(window) { mutableMapOf() }
        val before = panels.strongest()
        block(panels)
        val after = panels.strongest()
        if (panels.isEmpty()) requests.remove(window)
        if (after != before) apply(window, after)
    }

    private fun Map<Any, Float>.strongest() = values.maxOrNull() ?: 0f
}

private val windowBlurs = WindowBlurRequests<View> { root, radius ->
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        root.setRenderEffect(
            if (radius > 0f) RenderEffect.createBlurEffect(radius, radius, Shader.TileMode.CLAMP) else null,
        )
    }
}

/** Surface of Aurora panels: translucent over a blurred screen, opaque where there is no blur. */
@Composable
internal fun auroraPanelContainerColor(
    supportsBlurBehind: Boolean,
    colors: AuroraColors = AuroraTheme.colors,
): Color = when {
    colors.isEInk -> MaterialTheme.colorScheme.surfaceContainerHigh
    !supportsBlurBehind -> colors.surface
    colors.isDark -> Color.Black.copy(alpha = 0.60f)
    else -> Color.White.copy(alpha = 0.80f)
}

private const val AURORA_PANEL_BLUR_DIM = 0.18f

private val WINDOW_BLUR_RADIUS = 12.dp
private const val WINDOW_BLUR_STEPS = 20
private const val WINDOW_BLUR_FADE_MS = 180

/**
 * Aurora glass chrome for centered dialogs: transparent window, blurred screen behind
 * (Android 12+), translucent panel (70% black in dark / 88% white in light) with a thin rim.
 * Where blur is unavailable (older Android, E-Ink) the panel falls back to an opaque surface
 * and the classic dim scrim, so text never floats over a see-through background.
 *
 * Same language as NovelBookBuildDialog / ReaderPageActionsDialog / NovelImageActionsDialog,
 * extracted so dialogs do not re-copy the window-chrome boilerplate. Content owns its padding;
 * the column is height-bounded (680.dp), so children may use weight for scrollable regions.
 */
@Composable
fun AuroraBlurBehindDialog(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    dismissOnBackPress: Boolean = true,
    dismissOnClickOutside: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val colors = AuroraTheme.colors
    val supportsBlurBehind = rememberSupportsBlurBehind(colors.isEInk)
    val hostView = LocalView.current
    val shape = RoundedCornerShape(AURORA_DIALOG_CORNER_DP.dp)

    Dialog(
        onDismissRequest = onDismissRequest,
        properties = DialogProperties(
            dismissOnBackPress = dismissOnBackPress,
            dismissOnClickOutside = dismissOnClickOutside,
            usePlatformDefaultWidth = false,
        ),
    ) {
        val window = (LocalView.current.parent as? DialogWindowProvider)?.window

        LaunchedEffect(window, supportsBlurBehind) {
            window?.setBackgroundDrawable(ColorDrawable(AndroidColor.TRANSPARENT))
            window?.setDimAmount(if (supportsBlurBehind) AURORA_PANEL_BLUR_DIM else AURORA_DIALOG_FALLBACK_DIM)
        }
        BlurWindowBehindDialog(host = hostView, enabled = supportsBlurBehind)

        Surface(
            shape = shape,
            color = auroraPanelContainerColor(supportsBlurBehind, colors),
            tonalElevation = 0.dp,
            // Transparent window clips elevation shadows, so the card is rimmed instead.
            shadowElevation = 0.dp,
            modifier = modifier
                .fillMaxWidth(fraction = 0.92f)
                .widthIn(max = 480.dp)
                .heightIn(max = 680.dp)
                .border(width = 1.dp, color = auroraRimColor(), shape = shape),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                content = content,
            )
        }
    }
}

private const val AURORA_DIALOG_CORNER_DP = 28
private const val AURORA_DIALOG_FALLBACK_DIM = 0.26f
