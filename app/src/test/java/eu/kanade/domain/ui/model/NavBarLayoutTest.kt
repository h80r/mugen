package eu.kanade.domain.ui.model

import eu.kanade.tachiyomi.ui.browse.BrowseTab
import eu.kanade.tachiyomi.ui.history.HistoriesTab
import eu.kanade.tachiyomi.ui.home.HomeHubTab
import eu.kanade.tachiyomi.ui.library.anime.AnimeLibraryTab
import eu.kanade.tachiyomi.ui.more.MoreTab
import eu.kanade.tachiyomi.ui.updates.UpdatesTab
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class NavBarLayoutTest {

    private val order = listOf(AnimeLibraryTab, HomeHubTab, HistoriesTab, UpdatesTab, BrowseTab, MoreTab)

    @Test
    fun `every combination places each tab exactly once and in order`() {
        repeat(16) { mask ->
            val explore = mask and 1 != 0
            val history = mask and 2 != 0
            val updates = mask and 4 != 0
            val sources = mask and 8 != 0
            withClue("explore=$explore history=$history updates=$updates sources=$sources") {
                val layout = resolveNavBarLayout(
                    showExplore = explore,
                    showHistory = history,
                    showUpdates = updates,
                    showSources = sources,
                )

                (layout.barTabs + layout.moreTabs) shouldContainExactlyInAnyOrder order
                layout.barTabs shouldContainExactly order.filter { it in layout.barTabs }
                layout.moreTabs shouldContainExactly order.filter { it in layout.moreTabs }
                layout.barTabs.first() shouldBe AnimeLibraryTab
                layout.barTabs.last() shouldBe MoreTab
                (HomeHubTab in layout.barTabs) shouldBe explore
                (HistoriesTab in layout.barTabs) shouldBe history
                (UpdatesTab in layout.barTabs) shouldBe updates
                (BrowseTab in layout.barTabs) shouldBe sources
            }
        }
    }

    @Test
    fun `default switches show titles, explore, sources and more`() {
        val layout = resolveNavBarLayout(
            showExplore = true,
            showHistory = false,
            showUpdates = false,
            showSources = true,
        )

        layout.barTabs shouldContainExactly listOf(AnimeLibraryTab, HomeHubTab, BrowseTab, MoreTab)
        layout.moreTabs shouldContainExactly listOf(HistoriesTab, UpdatesTab)
    }
}
