package eu.kanade.presentation.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import eu.kanade.presentation.util.AuroraSheetWindowFx
import eu.kanade.presentation.util.auroraPanelContainerColor
import eu.kanade.presentation.util.rememberSupportsBlurBehind

/**
 * [AdaptiveSheet] in Aurora glass: translucent over the blurred screen behind it, or opaque with a scrim
 * where blur is unavailable.
 */
@Composable
fun AuroraGlassSheet(
    onDismissRequest: () -> Unit,
    modifier: Modifier = Modifier,
    enableSwipeDismiss: Boolean = true,
    supportsBlurBehind: Boolean = rememberSupportsBlurBehind(),
    containerColor: Color = auroraPanelContainerColor(supportsBlurBehind),
    applyStatusBarsPadding: Boolean = true,
    content: @Composable () -> Unit,
) {
    val hostView = LocalView.current
    // Starts closed, so the blur does not flash before the opening animation.
    var reveal by remember { mutableFloatStateOf(0f) }

    AdaptiveSheet(
        onDismissRequest = onDismissRequest,
        modifier = modifier,
        enableSwipeDismiss = enableSwipeDismiss,
        containerColor = containerColor,
        scrimAlpha = if (supportsBlurBehind) 0f else 0.5f,
        applyStatusBarsPadding = applyStatusBarsPadding,
        onRevealChange = { reveal = it },
    ) {
        AuroraSheetWindowFx(host = hostView, enabled = supportsBlurBehind, reveal = { reveal })
        content()
    }
}
