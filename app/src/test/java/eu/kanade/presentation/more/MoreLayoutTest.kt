package eu.kanade.presentation.more

import eu.kanade.domain.ui.model.NavBarLayout
import eu.kanade.domain.ui.model.resolveNavBarLayout
import eu.kanade.tachiyomi.ui.browse.BrowseTab
import eu.kanade.tachiyomi.ui.history.HistoriesTab
import eu.kanade.tachiyomi.ui.home.HomeHubTab
import eu.kanade.tachiyomi.ui.updates.UpdatesTab
import io.kotest.assertions.withClue
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class MoreLayoutTest {

    private val optionalTabs = listOf(HomeHubTab, HistoriesTab, UpdatesTab, BrowseTab)

    private fun forEveryBar(block: (NavBarLayout) -> Unit) {
        repeat(16) { mask ->
            val layout = resolveNavBarLayout(
                showExplore = mask and 1 != 0,
                showHistory = mask and 2 != 0,
                showUpdates = mask and 4 != 0,
                showSources = mask and 8 != 0,
            )
            withClue("bar=${layout.barTabs}") { block(layout) }
        }
    }

    @Test
    fun `every inventoried destination is reachable exactly once from the bar or more`() {
        forEveryBar { bar ->
            listOf(true, false).forEach { isDebug ->
                val more = resolveMoreLayout(bar, isDebug)
                val onBar = MoreEntry.entries.filter { it.tab != null && it.tab in bar.barTabs }
                val expected = MoreEntry.entries.filter {
                    isDebug ||
                        (it != MoreEntry.DebugAppUpdatePreview && it != MoreEntry.DebugUpdatedChangelogPreview)
                }

                withClue("debug=$isDebug") {
                    (onBar + more.grid + more.modes + more.list) shouldContainExactlyInAnyOrder expected
                }
            }
        }
    }

    @Test
    fun `every optional tab has an entry in more`() {
        MoreEntry.entries.mapNotNull { it.tab } shouldContainExactlyInAnyOrder optionalTabs
    }

    @Test
    fun `default bar shows the four shortcuts, the two modes and the list`() {
        val more = resolveMoreLayout(
            resolveNavBarLayout(showExplore = true, showHistory = false, showUpdates = false, showSources = true),
            isDebug = false,
        )

        more.grid shouldContainExactly
            listOf(MoreEntry.History, MoreEntry.Updates, MoreEntry.Stats, MoreEntry.Quotes)
        more.modes shouldContainExactly listOf(MoreEntry.DownloadedOnly, MoreEntry.Incognito)
        more.list shouldContainExactly listOf(MoreEntry.Settings)
    }

    @Test
    fun `tabs on the bar leave the grid and explore and sources join it when off`() {
        resolveMoreLayout(
            resolveNavBarLayout(showExplore = false, showHistory = true, showUpdates = true, showSources = false),
            isDebug = false,
        ).grid shouldContainExactly
            listOf(MoreEntry.Stats, MoreEntry.Quotes, MoreEntry.Explore, MoreEntry.Sources)
    }

    @Test
    fun `debug previews close the list`() {
        resolveMoreLayout(
            resolveNavBarLayout(showExplore = true, showHistory = false, showUpdates = false, showSources = true),
            isDebug = true,
        ).list.takeLast(2) shouldContainExactly
            listOf(MoreEntry.DebugAppUpdatePreview, MoreEntry.DebugUpdatedChangelogPreview)
    }

    @Test
    fun `tiles share a row only while their titles fit`() {
        fun columns(available: Float, tile: Float) =
            resolveMoreColumns(listOf(2, 1), availableWidth = available, spacing = 8f, tileWidth = tile)

        columns(available = 352f, tile = 172f) shouldBe 2
        columns(available = 352f, tile = 173f) shouldBe 1
        columns(available = 100f, tile = 500f) shouldBe 1
    }
}
