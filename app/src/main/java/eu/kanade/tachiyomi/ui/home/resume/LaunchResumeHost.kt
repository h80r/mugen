package eu.kanade.tachiyomi.ui.home.resume

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.calculateStartPadding
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import cafe.adriel.voyager.navigator.LocalNavigator
import cafe.adriel.voyager.navigator.Navigator
import cafe.adriel.voyager.navigator.currentOrThrow
import dev.chrisbanes.haze.HazeState
import eu.kanade.domain.base.BasePreferences
import eu.kanade.presentation.tutorial.LocalCoachMarkState
import eu.kanade.tachiyomi.ui.base.delegate.SecureActivityDelegate
import eu.kanade.tachiyomi.ui.history.HistoryContentTab
import eu.kanade.tachiyomi.ui.main.MainActivity
import eu.kanade.tachiyomi.ui.player.settings.PlayerPreferences
import eu.kanade.tachiyomi.ui.reader.ReaderActivity
import eu.kanade.tachiyomi.ui.reader.novel.NovelReaderScreen
import eu.kanade.tachiyomi.util.system.animatorDurationScale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get

/** Height of the snackbar on screen, so the launch card can stay above it. */
internal val LocalSnackbarHeight = staticCompositionLocalOf<MutableIntState> { mutableIntStateOf(0) }

/** Goes on the snackbar hosts of the main tabs. */
internal fun Modifier.reportSnackbarHeight(): Modifier = composed {
    val height = LocalSnackbarHeight.current
    onSizeChanged { height.intValue = it.height }
}

/**
 * Shows [LaunchResumeCard] once per launch, when the start screen can be used, over the tab content.
 *
 * @param contentPadding space taken by the navigation bar or rail.
 * @param isBlocked something else is using the bottom of the screen, such as the selection menu.
 */
@Composable
internal fun LaunchResumeHost(
    contentPadding: PaddingValues,
    isBlocked: Boolean,
    isEInkMode: Boolean,
    hazeState: HazeState?,
    session: LaunchResumeSession = LaunchResumeSession.current,
) {
    val context = LocalContext.current
    val navigator = LocalNavigator.currentOrThrow
    val scope = rememberCoroutineScope()
    val isWindowFocused = LocalWindowInfo.current.isWindowFocused
    val isTourActive = LocalCoachMarkState.current.activeTip != null
    val accessibilityManager = LocalAccessibilityManager.current
    val animate = !isEInkMode && context.animatorDurationScale > 0f

    val isPending = session.isPending
    val resume = session.resume
    LaunchedEffect(isPending, isWindowFocused, isTourActive) {
        if (!isPending || session.resume != null) return@LaunchedEffect
        val isReady = isReadyForLaunchResume(
            isOnboardingDone = Injekt.get<BasePreferences>().shownOnboardingFlow().get(),
            isAppLocked = SecureActivityDelegate.isAppLocked(),
            isTourActive = isTourActive,
            isWindowFocused = isWindowFocused,
        )
        if (!isReady) return@LaunchedEffect
        val duration = accessibilityManager?.calculateRecommendedTimeoutMillis(
            originalTimeoutMillis = LAUNCH_RESUME_DURATION_MS,
            containsText = true,
            containsControls = true,
        ) ?: LAUNCH_RESUME_DURATION_MS
        session.show(GetLaunchResume().await(), duration)
    }

    var isTouched by remember(resume) { mutableStateOf(false) }
    val isVisible = resume != null && !isBlocked && !isTourActive
    val isRunning = isVisible && isWindowFocused && !isTouched
    LaunchedEffect(resume, isRunning, animate) {
        if (!isRunning) return@LaunchedEffect
        if (animate) {
            val initial = session.remainingMillis
            val start = withFrameNanos { it }
            while (session.resume != null) {
                withFrameNanos { session.updateRemaining(initial - (it - start) / 1_000_000) }
            }
        } else {
            while (session.resume != null) {
                delay(STEP_MS)
                session.updateRemaining(session.remainingMillis - STEP_MS)
            }
        }
    }

    // Kept while the card fades out
    var lastResume by remember { mutableStateOf(resume) }
    if (resume != null) lastResume = resume

    val snackbarHeight = LocalSnackbarHeight.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                start = contentPadding.calculateStartPadding(LocalLayoutDirection.current),
                bottom = contentPadding.calculateBottomPadding(),
            )
            .windowInsetsPadding(
                WindowInsets.navigationBars.union(WindowInsets.displayCutout).only(
                    // The bar already includes the system inset below it
                    if (contentPadding.calculateBottomPadding() > 0.dp) {
                        WindowInsetsSides.End
                    } else {
                        WindowInsetsSides.End + WindowInsetsSides.Bottom
                    },
                ),
            )
            .offset { IntOffset(0, -snackbarHeight.intValue) }
            .padding(12.dp),
        contentAlignment = Alignment.BottomEnd,
    ) {
        AnimatedVisibility(
            visible = isVisible,
            enter = if (animate) slideInHorizontally { it } + fadeIn() else EnterTransition.None,
            exit = if (animate) fadeOut() else ExitTransition.None,
        ) {
            lastResume?.let { shown ->
                LaunchResumeCard(
                    resume = shown,
                    remainingFraction = { session.remainingMillis.toFloat() / session.durationMillis },
                    animate = animate,
                    hazeState = hazeState,
                    onClick = {
                        // Still tappable while fading out
                        if (session.resume != null) {
                            session.cancel()
                            scope.launch { openLaunchResume(context, navigator, shown) }
                        }
                    },
                    onDismiss = session::cancel,
                    onTouchChanged = { isTouched = it },
                )
            }
        }
    }
}

/** Readers and players go to the saved position by themselves. */
private suspend fun openLaunchResume(context: Context, navigator: Navigator, resume: LaunchResume) {
    val itemId = resume.target.item.id
    when (resume.media) {
        HistoryContentTab.ANIME -> MainActivity.startPlayerActivity(
            context = context,
            animeId = resume.entryId,
            episodeId = itemId,
            extPlayer = Injekt.get<PlayerPreferences>().alwaysUseExternalPlayer().get(),
        )
        HistoryContentTab.MANGA ->
            context.startActivity(ReaderActivity.newIntent(context, resume.entryId, itemId))
        HistoryContentTab.NOVEL -> navigator.push(NovelReaderScreen(itemId))
    }
}

/** Without animations the border drains in whole seconds. */
private const val STEP_MS = 1_000L
