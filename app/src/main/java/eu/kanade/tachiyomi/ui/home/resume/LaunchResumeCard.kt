package eu.kanade.tachiyomi.ui.home.resume

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.chrisbanes.haze.HazeState
import eu.kanade.domain.ui.model.EInkProfile
import eu.kanade.presentation.components.auroraGlassBar
import eu.kanade.presentation.entries.components.ItemCover
import eu.kanade.presentation.theme.AuroraColors
import eu.kanade.presentation.theme.AuroraTheme
import eu.kanade.presentation.util.formatChapterNumber
import eu.kanade.presentation.util.formatEpisodeNumber
import eu.kanade.tachiyomi.ui.history.HistoryContentTab
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.i18n.stringResource
import kotlin.math.abs

/**
 * Offers to resume the last title seen: tap to open, drag sideways to dismiss. It is only the cover:
 * the border color tells the media type and the icon tells a new item from one already started.
 *
 * @param remainingFraction read only while drawing, so the draining border never recomposes the card.
 * @param animate false on E-Ink or with system animations off.
 * @param onTouchChanged true while a finger is on the card or it is still moving.
 */
@Composable
internal fun LaunchResumeCard(
    resume: LaunchResume,
    remainingFraction: () -> Float,
    animate: Boolean,
    hazeState: HazeState?,
    onClick: () -> Unit,
    onDismiss: () -> Unit,
    onTouchChanged: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AuroraTheme.colorsForCurrentTheme()
    val isMonochrome = colors.eInkProfile == EInkProfile.MONOCHROME
    val borderColor = if (isMonochrome) colors.textPrimary else resume.media.resumeColor()
    val trackColor = colors.textPrimary.copy(alpha = 0.18f)
    val action = launchResumeActionText(resume, isSpoken = true)
    val dismissLabel = stringResource(AYMR.strings.launch_resume_dismiss)
    val scope = rememberCoroutineScope()
    val offset = remember { Animatable(0f) }
    var width by remember { mutableFloatStateOf(0f) }
    var isSettling by remember { mutableStateOf(false) }
    var isHeld by remember { mutableStateOf(false) }
    var isTooltipVisible by remember { mutableStateOf(false) }
    val currentOnTouchChanged by rememberUpdatedState(onTouchChanged)

    LaunchedEffect(isTooltipVisible, isHeld) {
        if (isTooltipVisible && !isHeld) {
            delay(TOOLTIP_LINGER_MS)
            isTooltipVisible = false
        }
    }

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.End,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AnimatedVisibility(
            visible = isTooltipVisible,
            enter = if (animate) fadeIn() else EnterTransition.None,
            exit = if (animate) fadeOut() else ExitTransition.None,
        ) {
            ActionTooltip(launchResumeActionText(resume, isSpoken = false), colors, hazeState)
        }
        Box(
            modifier = Modifier
                .onSizeChanged { width = it.width.toFloat() }
                .graphicsLayer {
                    translationX = offset.value
                    alpha = if (animate && width > 0f) 1f - (abs(offset.value) / width).coerceIn(0f, 1f) else 1f
                }
                .pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        currentOnTouchChanged(true)
                        isHeld = true
                        try {
                            do {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                            } while (event.changes.any { it.pressed })
                        } finally {
                            isHeld = false
                            if (!isSettling) currentOnTouchChanged(false)
                        }
                    }
                }
                .draggable(
                    state = rememberDraggableState { delta ->
                        scope.launch { offset.snapTo(offset.value + delta) }
                    },
                    orientation = Orientation.Horizontal,
                    onDragStopped = { velocity ->
                        isSettling = true
                        val direction = resolveCardDismissDirection(offset.value, velocity, width)
                        if (direction != 0) {
                            if (animate) offset.animateTo(direction * width * 1.2f, initialVelocity = velocity)
                            onDismiss()
                        } else {
                            if (animate) offset.animateTo(0f) else offset.snapTo(0f)
                        }
                        isSettling = false
                        onTouchChanged(false)
                    },
                )
                .drawBehind {
                    drawRemainingBorder(borderColor, trackColor, remainingFraction())
                }
                .padding(BORDER_WIDTH)
                .clip(RoundedCornerShape(COVER_RADIUS))
                .combinedClickable(
                    onClick = onClick,
                    // Holding explains the icon and pauses the time; letting go must not open the title
                    onLongClick = { isTooltipVisible = true },
                )
                .clearAndSetSemantics {
                    contentDescription = "$action. ${resume.title}"
                    role = Role.Button
                    liveRegion = LiveRegionMode.Polite
                    onClick {
                        onClick()
                        true
                    }
                    customActions = listOf(
                        CustomAccessibilityAction(dismissLabel) {
                            onDismiss()
                            true
                        },
                    )
                },
        ) {
            ItemCover.Book(
                data = resume.cover,
                modifier = Modifier.width(COVER_WIDTH),
                shape = RoundedCornerShape(COVER_RADIUS),
            )
            Icon(
                // History goes back to where it stopped, skip goes to a new one
                imageVector = if (resume.target.action == ResumeAction.CONTINUE) {
                    Icons.Filled.History
                } else {
                    Icons.Filled.SkipNext
                },
                contentDescription = null,
                tint = if (isMonochrome) colors.background else MEDIA_ICON_COLOR,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(5.dp)
                    .size(20.dp)
                    .background(borderColor, CircleShape)
                    .padding(3.dp),
            )
        }
    }
}

/** Says in words what the icon means, above the card. TalkBack already hears it from the card. */
@Composable
private fun ActionTooltip(text: String, colors: AuroraColors, hazeState: HazeState?) {
    Text(
        text = text,
        color = colors.textPrimary,
        style = MaterialTheme.typography.labelLarge,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .widthIn(max = 240.dp)
            // The same glass as the navigation bar
            .auroraGlassBar(colors, RoundedCornerShape(14.dp), hazeState)
            .padding(horizontal = 14.dp, vertical = 8.dp)
            .clearAndSetSemantics {},
    )
}

/**
 * The remaining time as a border: it starts whole and empties counterclockwise from the top, so
 * what is left always runs clockwise from the top center.
 */
private fun DrawScope.drawRemainingBorder(color: Color, trackColor: Color, fraction: Float) {
    val stroke = BORDER_WIDTH.toPx()
    val inset = stroke / 2
    val radius = COVER_RADIUS.toPx() + inset
    val right = size.width - inset
    val bottom = size.height - inset
    val diameter = radius * 2
    val border = Path().apply {
        moveTo(size.width / 2, inset)
        lineTo(right - radius, inset)
        arcTo(Rect(right - diameter, inset, right, inset + diameter), -90f, 90f, false)
        lineTo(right, bottom - radius)
        arcTo(Rect(right - diameter, bottom - diameter, right, bottom), 0f, 90f, false)
        lineTo(inset + radius, bottom)
        arcTo(Rect(inset, bottom - diameter, inset + diameter, bottom), 90f, 90f, false)
        lineTo(inset, inset + radius)
        arcTo(Rect(inset, inset, inset + diameter, inset + diameter), 180f, 90f, false)
        close()
    }
    drawPath(border, trackColor, style = Stroke(stroke))

    val measure = PathMeasure().apply { setPath(border, forceClosed = false) }
    val remaining = Path()
    measure.getSegment(0f, measure.length * fraction.coerceIn(0f, 1f), remaining)
    drawPath(remaining, color, style = Stroke(stroke, cap = StrokeCap.Round))
}

/** Tells the media type apart; fixed, so it means the same in every theme. */
private fun HistoryContentTab.resumeColor(): Color = when (this) {
    HistoryContentTab.ANIME -> Color(0xFFF0567A)
    HistoryContentTab.MANGA -> Color(0xFF3B9EFF)
    HistoryContentTab.NOVEL -> Color(0xFFF5A623)
}

/** TalkBack hears whole words, while the tooltip shortens them to stay small. */
@Composable
private fun launchResumeActionText(resume: LaunchResume, isSpoken: Boolean): String {
    val item = resume.target.item
    val isContinue = resume.target.action == ResumeAction.CONTINUE
    val number = item.number ?: return stringResource(
        if (isContinue) {
            AYMR.strings.launch_resume_continue_unnumbered
        } else {
            AYMR.strings.launch_resume_start_unnumbered
        },
        item.name,
    )
    if (resume.media == HistoryContentTab.ANIME) {
        val text = when {
            isSpoken && isContinue -> AYMR.strings.launch_resume_continue_episode
            isSpoken -> AYMR.strings.launch_resume_start_episode
            isContinue -> AYMR.strings.launch_resume_continue_episode_short
            else -> AYMR.strings.launch_resume_start_episode_short
        }
        return stringResource(text, formatEpisodeNumber(number))
    }
    val text = when {
        isSpoken && isContinue -> AYMR.strings.launch_resume_continue_chapter
        isSpoken -> AYMR.strings.launch_resume_start_chapter
        isContinue -> AYMR.strings.launch_resume_continue_chapter_short
        else -> AYMR.strings.launch_resume_start_chapter_short
    }
    return stringResource(text, formatChapterNumber(number))
}

/** -1 or 1 when the drag was long or fast enough to dismiss the card that way, 0 to put it back. */
internal fun resolveCardDismissDirection(offset: Float, velocity: Float, width: Float): Int {
    if (width <= 0f) return 0
    // A fling back towards the resting place means the user changed their mind.
    val isFling = abs(velocity) > DISMISS_VELOCITY && velocity * offset > 0
    val isFlingBack = abs(velocity) > DISMISS_VELOCITY && velocity * offset < 0
    val isFar = abs(offset) > width * DISMISS_FRACTION
    return if (isFling || (isFar && !isFlingBack)) if (offset > 0) 1 else -1 else 0
}

private val COVER_WIDTH = 80.dp
private val COVER_RADIUS = 14.dp
private val BORDER_WIDTH = 4.dp
private val MEDIA_ICON_COLOR = Color(0xFF101418)

/** The tooltip stays a little after the finger leaves, long enough to read it. */
private const val TOOLTIP_LINGER_MS = 1_500L

private const val DISMISS_FRACTION = 0.35f
private const val DISMISS_VELOCITY = 800f
