package eu.kanade.presentation.reader.components

import android.view.Window
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.shape.ZeroCornerSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.components.AuroraGlassSheet
import eu.kanade.presentation.reader.settings.auroraRimColor
import eu.kanade.presentation.theme.AuroraTheme
import eu.kanade.presentation.util.auroraPanelContainerColor
import eu.kanade.presentation.util.rememberSupportsBlurBehind

/**
 * Translucent Aurora glass sheet shared by the manga reader sheets (quick settings, reading mode,
 * orientation, chapter list).
 *
 * Window blur/dim track the sheet reveal, but the flags are set once (no add/clear thrash) to avoid
 * open flicker. The border shape matches the phone sheet (top corners only) so the top rim does not
 * leave a phantom edge while dragging.
 */
@Composable
internal fun AuroraReaderSheet(
    onDismissRequest: () -> Unit,
    // Drawn over the full sheet surface (including the handle strip), behind all content:
    // texture veils, hanging ribbons, etc.
    glassOverlay: (@Composable BoxScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val aurora = AuroraTheme.colors
    val baseScheme = MaterialTheme.colorScheme
    // Start closed — initial 1f + closed offset used to flash full blur before open anim.
    val supportsBlurBehind = rememberSupportsBlurBehind(aurora.isEInk)

    val sheetContainer = auroraPanelContainerColor(supportsBlurBehind, aurora)
    val auroraScheme = remember(baseScheme, aurora, sheetContainer) {
        baseScheme.copy(
            primary = aurora.accent,
            onPrimary = if (aurora.isDark) aurora.background else Color.White,
            surfaceContainerHigh = sheetContainer,
            surfaceContainerHighest = sheetContainer,
            secondaryContainer = aurora.accent.copy(alpha = 0.22f),
            onSecondaryContainer = aurora.accent,
        )
    }
    // Must match PhoneAdaptiveSheet Surface shape (top rounded, bottom flush).
    val sheetShape = MaterialTheme.shapes.extraLarge.copy(
        bottomStart = ZeroCornerSize,
        bottomEnd = ZeroCornerSize,
    )

    MaterialTheme(
        colorScheme = auroraScheme,
        shapes = MaterialTheme.shapes,
        typography = MaterialTheme.typography,
    ) {
        AuroraGlassSheet(
            onDismissRequest = onDismissRequest,
            // Border shape == surface shape → no floating top rim ghost while offsetting.
            modifier = Modifier.border(
                width = 1.dp,
                color = auroraRimColor(),
                shape = sheetShape,
            ),
            supportsBlurBehind = supportsBlurBehind,
            containerColor = sheetContainer,
            applyStatusBarsPadding = false,
        ) {
            Box {
                glassOverlay?.invoke(this)
                Column {
                    AuroraSheetDragHandle()
                    content()
                    Spacer(Modifier.height(4.dp))
                }
            }
        }
    }
}

@Composable
private fun AuroraSheetDragHandle() {
    val aurora = AuroraTheme.colors
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp, bottom = 4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .width(36.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(
                    if (aurora.isDark) {
                        Color.White.copy(alpha = 0.22f)
                    } else {
                        Color.Black.copy(alpha = 0.18f)
                    },
                ),
        )
    }
}
