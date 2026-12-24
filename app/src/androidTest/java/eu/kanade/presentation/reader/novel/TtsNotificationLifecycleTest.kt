package eu.kanade.presentation.reader.novel

import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Test
import org.junit.runner.RunWith

// Method names use snake_case identifiers on purpose: backquoted names with spaces are
// rejected by D8 for DEX < 040 (minSdk 26), which broke dexing of the whole androidTest suite.
@RunWith(AndroidJUnit4::class)
class TtsNotificationLifecycleTest {

    @Test
    fun notificationDoesNotAppearWhenOpeningChaptersWithTtsDisabled() {
        // TODO: Implement test
    }

    @Test
    fun notificationDoesNotAppearWhenTtsIsEnabledButNotActivelyPlaying() {
        // TODO: Implement test
    }

    @Test
    fun notificationAppearsWhenTtsIsEnabledAndPlaying() {
        // TODO: Implement test
    }

    @Test
    fun notificationRemainsWhenTtsIsDisabledWhilePaused() {
        // TODO: Implement test
    }

    @Test
    fun notificationDisappearsWhenExplicitlyStoppedWhilePaused() {
        // TODO: Implement test
    }

    @Test
    fun notificationDoesNotReappearWhenSwipedAwayAndTtsDisabled() {
        // TODO: Implement test
    }
}
