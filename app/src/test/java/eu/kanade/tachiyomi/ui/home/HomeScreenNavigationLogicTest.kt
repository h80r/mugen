package eu.kanade.tachiyomi.ui.home

import android.content.res.Configuration
import eu.kanade.domain.ui.model.resolveNavBarLayout
import eu.kanade.tachiyomi.ui.browse.BrowseTab
import eu.kanade.tachiyomi.ui.library.anime.AnimeLibraryTab
import eu.kanade.tachiyomi.ui.more.MoreTab
import eu.kanade.tachiyomi.ui.updates.UpdatesTab
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class HomeScreenNavigationLogicTest {

    private val layout = resolveNavBarLayout(
        showExplore = true,
        showHistory = false,
        showUpdates = false,
        showSources = true,
    )

    @Test
    fun `back returns to the start screen from any other tab, on the bar or not`() {
        shouldHandleBackInHome(currentTab = BrowseTab, defaultTab = AnimeLibraryTab) shouldBe true
        shouldHandleBackInHome(currentTab = UpdatesTab, defaultTab = AnimeLibraryTab) shouldBe true
    }

    @Test
    fun `back leaves the app from the start screen, on the bar or not`() {
        shouldHandleBackInHome(currentTab = AnimeLibraryTab, defaultTab = AnimeLibraryTab) shouldBe false
        shouldHandleBackInHome(currentTab = UpdatesTab, defaultTab = UpdatesTab) shouldBe false
    }

    @Test
    fun `tabs slide following the bar order, with the ones off the bar at the end`() {
        tabDirection(AnimeLibraryTab, BrowseTab, layout) shouldBe 1
        tabDirection(BrowseTab, AnimeLibraryTab, layout) shouldBe -1
        tabDirection(MoreTab, UpdatesTab, layout) shouldBe 1
        tabDirection(UpdatesTab, AnimeLibraryTab, layout) shouldBe -1
    }

    @Test
    fun `navigation goes to the side only in landscape`() {
        shouldUseNavigationRail(Configuration.ORIENTATION_LANDSCAPE) shouldBe true
        shouldUseNavigationRail(Configuration.ORIENTATION_PORTRAIT) shouldBe false
        shouldUseNavigationRail(Configuration.ORIENTATION_UNDEFINED) shouldBe false
    }

    @Test
    fun `library open tab resolves to aurora library tab`() {
        resolveLibraryTabForOpenTab() shouldBe AnimeLibraryTab
    }
}
