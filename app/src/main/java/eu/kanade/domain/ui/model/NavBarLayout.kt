package eu.kanade.domain.ui.model

import eu.kanade.presentation.util.Tab
import eu.kanade.tachiyomi.ui.browse.BrowseTab
import eu.kanade.tachiyomi.ui.history.HistoriesTab
import eu.kanade.tachiyomi.ui.home.HomeHubTab
import eu.kanade.tachiyomi.ui.library.anime.AnimeLibraryTab
import eu.kanade.tachiyomi.ui.more.MoreTab
import eu.kanade.tachiyomi.ui.updates.UpdatesTab

/**
 * Where each main tab is reachable from: the navigation bar ([barTabs]) or the «More» screen
 * ([moreTabs]). Every main tab is in exactly one of the two lists.
 */
data class NavBarLayout(
    val barTabs: List<Tab>,
    val moreTabs: List<Tab>,
)

/**
 * Splits the main tabs between the bar and the «More» screen, keeping the same relative order in
 * both. The library and «More» itself are always on the bar.
 */
fun resolveNavBarLayout(
    showExplore: Boolean,
    showHistory: Boolean,
    showUpdates: Boolean,
    showSources: Boolean,
): NavBarLayout {
    val (barTabs, moreTabs) = listOf(
        AnimeLibraryTab to true,
        HomeHubTab to showExplore,
        HistoriesTab to showHistory,
        UpdatesTab to showUpdates,
        BrowseTab to showSources,
        MoreTab to true,
    ).partition { (_, onBar) -> onBar }

    return NavBarLayout(
        barTabs = barTabs.map { (tab, _) -> tab },
        moreTabs = moreTabs.map { (tab, _) -> tab },
    )
}
