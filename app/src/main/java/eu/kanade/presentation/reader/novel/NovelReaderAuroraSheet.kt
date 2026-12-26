package eu.kanade.presentation.reader.novel

import androidx.compose.foundation.border
import androidx.compose.foundation.shape.ZeroCornerSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import eu.kanade.presentation.components.AuroraGlassSheet
import eu.kanade.presentation.reader.settings.auroraRimColor
import eu.kanade.presentation.theme.AuroraTheme
import eu.kanade.presentation.util.auroraPanelContainerColor
import eu.kanade.presentation.util.rememberSupportsBlurBehind

/** Shared Aurora glass chrome for reader sheets, including progressive window effects. */
@Composable
internal fun NovelReaderAuroraSheet(
    onDismissRequest: () -> Unit,
    content: @Composable () -> Unit,
) {
    val aurora = AuroraTheme.colors
    val baseScheme = MaterialTheme.colorScheme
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
            modifier = Modifier.border(1.dp, auroraRimColor(), sheetShape),
            supportsBlurBehind = supportsBlurBehind,
            containerColor = sheetContainer,
            applyStatusBarsPadding = false,
            content = content,
        )
    }
}
