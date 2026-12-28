package eu.kanade.tachiyomi.ui.setting

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class SettingsPanesTest {

    @Test
    fun `a phone with the tablet interface forced uses one pane in portrait and two in landscape`() {
        useTwoSettingsPanes(isTabletUi = true, windowWidthDp = 411) shouldBe false
        useTwoSettingsPanes(isTabletUi = true, windowWidthDp = 891) shouldBe true
    }

    @Test
    fun `without the tablet interface there is always one pane`() {
        useTwoSettingsPanes(isTabletUi = false, windowWidthDp = 891) shouldBe false
    }
}
