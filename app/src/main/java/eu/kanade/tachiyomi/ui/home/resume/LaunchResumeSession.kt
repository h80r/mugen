package eu.kanade.tachiyomi.ui.home.resume

import android.content.Intent
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * The one chance the resume card gets on each launch. It lives outside the composition so that a
 * rotation keeps the remaining time instead of starting over.
 */
@Stable
internal class LaunchResumeSession {

    /** True from the launch until the card is gone for good, or the user went somewhere else. */
    var isPending by mutableStateOf(false)
        private set

    /** What the card shows; null while it is not on screen. */
    var resume by mutableStateOf<LaunchResume?>(null)
        private set

    var durationMillis by mutableLongStateOf(LAUNCH_RESUME_DURATION_MS)
        private set

    var remainingMillis by mutableLongStateOf(LAUNCH_RESUME_DURATION_MS)
        private set

    fun start() {
        resume = null
        isPending = true
    }

    /** The time starts counting here, not at launch. A null [resume] means there is nothing to offer. */
    fun show(resume: LaunchResume?, durationMillis: Long = LAUNCH_RESUME_DURATION_MS) {
        if (!isPending) return
        if (resume == null) return cancel()
        this.durationMillis = durationMillis
        remainingMillis = durationMillis
        this.resume = resume
    }

    fun updateRemaining(millis: Long) {
        if (resume == null) return
        remainingMillis = millis.coerceIn(0, durationMillis)
        if (remainingMillis == 0L) cancel()
    }

    fun cancel() {
        isPending = false
        resume = null
    }

    companion object {
        /** Shared by `MainActivity`, which knows how the app was opened, and `HomeScreen`. */
        val current = LaunchResumeSession()
    }
}

internal const val LAUNCH_RESUME_DURATION_MS = 5_000L

/**
 * Whether this launch may offer the card.
 *
 * @param isEnabled the user kept the card on in the settings.
 * @param isLaunch false when the activity is being recreated (rotation, process restoration).
 * @param openedDestination the intent already took the user somewhere.
 * @param wasIncognito incognito mode was on when the app was last used; the launch turns it off.
 */
internal fun shouldOfferLaunchResume(
    isEnabled: Boolean,
    isLaunch: Boolean,
    intentAction: String?,
    openedDestination: Boolean,
    wasIncognito: Boolean,
): Boolean = isEnabled &&
    isLaunch &&
    intentAction == Intent.ACTION_MAIN &&
    !openedDestination &&
    !wasIncognito

/** Whether the user can see and use the start screen now; until then the card is held back. */
internal fun isReadyForLaunchResume(
    isOnboardingDone: Boolean,
    isAppLocked: Boolean,
    isTourActive: Boolean,
    isWindowFocused: Boolean,
): Boolean = isOnboardingDone && !isAppLocked && !isTourActive && isWindowFocused

/** Leaving the app gives up on the card, except when it is only locked or rotating. */
internal fun shouldCancelLaunchResumeOnStop(
    isChangingConfigurations: Boolean,
    isAppLocked: Boolean,
): Boolean = !isChangingConfigurations && !isAppLocked
