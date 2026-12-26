package eu.kanade.tachiyomi.ui.home.resume

import android.content.Intent
import eu.kanade.tachiyomi.ui.history.HistoryContentTab
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class LaunchResumeSessionTest {

    private val session = LaunchResumeSession()
    private val resume = LaunchResume(
        media = HistoryContentTab.MANGA,
        entryId = 1,
        title = "Title",
        cover = Unit,
        target = ResumeTarget(ResumeItem(12, "Chapter 12", 12.0, isFinished = false), ResumeAction.CONTINUE),
    )

    @Test
    fun `only a plain launch offers the card`() {
        offer() shouldBe true
        offer(isEnabled = false) shouldBe false
        offer(isLaunch = false) shouldBe false
        offer(openedDestination = true) shouldBe false
        offer(wasIncognito = true) shouldBe false
        offer(intentAction = "eu.kanade.tachiyomi.SHOW_RECENTLY_UPDATED") shouldBe false
        offer(intentAction = Intent.ACTION_VIEW) shouldBe false
        offer(intentAction = null) shouldBe false
    }

    @Test
    fun `the card waits until the start screen can be used`() {
        ready() shouldBe true
        ready(isOnboardingDone = false) shouldBe false
        ready(isAppLocked = true) shouldBe false
        ready(isTourActive = true) shouldBe false
        ready(isWindowFocused = false) shouldBe false
    }

    @Test
    fun `leaving the app gives up on the card, but locking or rotating does not`() {
        shouldCancelLaunchResumeOnStop(isChangingConfigurations = false, isAppLocked = false) shouldBe true
        shouldCancelLaunchResumeOnStop(isChangingConfigurations = true, isAppLocked = false) shouldBe false
        shouldCancelLaunchResumeOnStop(isChangingConfigurations = false, isAppLocked = true) shouldBe false
    }

    @Test
    fun `nothing is shown without a launch`() {
        session.show(resume)
        session.resume shouldBe null
    }

    @Test
    fun `navigating before the card appears cancels it`() {
        session.start()
        session.cancel()
        session.show(resume)
        session.resume shouldBe null
    }

    @Test
    fun `the card goes away when its time is up and does not return`() {
        session.start()
        session.show(resume)
        session.updateRemaining(1)
        session.resume shouldBe resume

        session.updateRemaining(-10)
        session.resume shouldBe null
        session.isPending shouldBe false
        session.show(resume)
        session.resume shouldBe null
    }

    @Test
    fun `having nothing to offer ends the session`() {
        session.start()
        session.show(null)
        session.isPending shouldBe false
    }

    @Test
    fun `a new launch gets its full time again`() {
        session.start()
        session.show(resume)
        session.updateRemaining(100)

        session.start()
        session.resume shouldBe null
        session.show(resume)
        session.remainingMillis shouldBe LAUNCH_RESUME_DURATION_MS
    }

    private fun offer(
        isEnabled: Boolean = true,
        isLaunch: Boolean = true,
        intentAction: String? = Intent.ACTION_MAIN,
        openedDestination: Boolean = false,
        wasIncognito: Boolean = false,
    ) = shouldOfferLaunchResume(isEnabled, isLaunch, intentAction, openedDestination, wasIncognito)

    private fun ready(
        isOnboardingDone: Boolean = true,
        isAppLocked: Boolean = false,
        isTourActive: Boolean = false,
        isWindowFocused: Boolean = true,
    ) = isReadyForLaunchResume(isOnboardingDone, isAppLocked, isTourActive, isWindowFocused)
}
