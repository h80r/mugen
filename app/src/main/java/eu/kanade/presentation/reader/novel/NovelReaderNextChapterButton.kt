package eu.kanade.presentation.reader.novel

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import eu.kanade.presentation.entries.components.aurora.AuroraHeroCtaMode
import eu.kanade.presentation.entries.components.aurora.AuroraTitleHeroActionButton
import eu.kanade.presentation.entries.components.aurora.resolveAuroraHeroCtaSurfaceSpec
import eu.kanade.presentation.theme.AuroraColors
import eu.kanade.presentation.theme.AuroraTheme
import tachiyomi.i18n.MR
import tachiyomi.presentation.core.i18n.stringResource
import kotlin.math.roundToInt

/** The end-of-chapter button needs a chapter to open and a loaded text to sit after. */
internal fun shouldShowNextChapterButton(
    nextChapterId: Long?,
    contentItemsCount: Int,
): Boolean {
    return nextChapterId != null && contentItemsCount > 0
}

/** End-of-chapter button for the native scroll reader: the title screen's main button. */
@Composable
internal fun NovelReaderNextChapterButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    AuroraTitleHeroActionButton(
        hasProgress = true,
        actionLabel = stringResource(MR.strings.action_next_chapter),
        icon = Icons.Filled.SkipNext,
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 21.dp)
            .height(54.dp),
        textSize = 18.sp,
        textWeight = FontWeight.Bold,
        // The reader background is chosen apart from the app theme and may be light under a dark theme.
        underlay = AuroraTheme.colors.background,
    )
}

/** CSS counterpart of [NovelReaderNextChapterButton]'s surface, for the WebView reader. */
internal fun buildWebReaderNextChapterButtonCss(colors: AuroraColors, mode: AuroraHeroCtaMode): String {
    val spec = resolveAuroraHeroCtaSurfaceSpec(mode, isDark = colors.isDark, isHome = false)
    val isGlass = mode == AuroraHeroCtaMode.Aurora
    val containerEnd = if (spec.usesGradient) colors.accentVariant else colors.accent
    val glow = { alpha: Float -> cssRgba(colors.accent, spec.innerGlowAlpha * alpha) }
    val highlight = { alpha: Float -> cssRgba(Color.White, spec.highlightAlpha * alpha) }
    // CSS paints the first layer on top.
    val layers = buildList {
        if (isGlass && !colors.isEInk) {
            add("linear-gradient(${highlight(1f)},${highlight(0.48f)} 34%,${highlight(0f)} 68%)")
            add("linear-gradient(${glow(0f)},${glow(0.18f)} 46%,${glow(0.58f)} 78%,${glow(1f)})")
        }
        add(
            "linear-gradient(${cssRgba(colors.accent, spec.containerAlpha)}," +
                "${cssRgba(containerEnd, spec.containerAlpha)})",
        )
    }
    val contentColor = when {
        !isGlass -> colors.textOnAccent
        colors.isDark -> colors.ctaContentOnGlassDark
        else -> Color.White
    }
    val textShadow = if (isGlass) "0 1px 1px rgba(0,0,0,0.26)" else "none"
    return "background:${layers.joinToString(",")},${cssRgba(colors.background, 1f)} !important;" +
        "border:1px solid ${cssRgba(Color.White, spec.borderAlpha)} !important;" +
        "color:${cssRgba(contentColor, 1f)} !important;text-shadow:$textShadow !important;"
}

private fun cssRgba(color: Color, alpha: Float): String {
    val (red, green, blue) = listOf(color.red, color.green, color.blue).map { (it * 255).roundToInt() }
    return "rgba($red,$green,$blue,${(alpha * 1000).roundToInt() / 1000f})"
}
