package eu.kanade.tachiyomi.ui.home

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import tachiyomi.i18n.aniyomi.AYMR

class HomeHubWelcomeTitleTest {

    @Test
    fun `anime keeps the watching title`() {
        resolveWelcomeTitle(HomeHubSection.Anime) shouldBe AYMR.strings.aurora_welcome_title
    }

    @Test
    fun `manga and novel use the reading title`() {
        resolveWelcomeTitle(HomeHubSection.Manga) shouldBe AYMR.strings.aurora_welcome_title_reading
        resolveWelcomeTitle(HomeHubSection.Novel) shouldBe AYMR.strings.aurora_welcome_title_reading
    }
}
