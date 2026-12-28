package eu.kanade.presentation.more

import dev.icerock.moko.resources.StringResource
import eu.kanade.domain.ui.model.NavBarLayout
import eu.kanade.presentation.util.Tab
import eu.kanade.tachiyomi.ui.browse.BrowseTab
import eu.kanade.tachiyomi.ui.history.HistoriesTab
import eu.kanade.tachiyomi.ui.home.HomeHubTab
import eu.kanade.tachiyomi.ui.updates.UpdatesTab
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR

/** Everything the «More» screen can offer. [tab] is set for main tabs that may be on the bar instead. */
enum class MoreEntry(val titleRes: StringResource, val tab: Tab? = null) {
    History(MR.strings.history, HistoriesTab),
    Updates(MR.strings.label_recent_updates, UpdatesTab),
    Stats(AYMR.strings.aurora_statistics),
    Quotes(AYMR.strings.aurora_quotes),
    Explore(AYMR.strings.tab_explore, HomeHubTab),
    Sources(MR.strings.label_sources, BrowseTab),
    DownloadedOnly(AYMR.strings.aurora_downloaded_only),
    Incognito(AYMR.strings.aurora_incognito_mode),
    Settings(AYMR.strings.aurora_settings),
    DebugAppUpdatePreview(AYMR.strings.debug_app_update_preview),
    DebugUpdatedChangelogPreview(AYMR.strings.debug_updated_changelog_preview),
}

data class MoreLayout(
    val grid: List<MoreEntry>,
    val modes: List<MoreEntry>,
    val list: List<MoreEntry>,
)

/** Entries of the «More» screen: main tabs only show up in the grid while they are off the bar. */
fun resolveMoreLayout(navBarLayout: NavBarLayout, isDebug: Boolean): MoreLayout = MoreLayout(
    grid = listOf(
        MoreEntry.History,
        MoreEntry.Updates,
        MoreEntry.Stats,
        MoreEntry.Quotes,
        MoreEntry.Explore,
        MoreEntry.Sources,
    ).filter { it.tab == null || it.tab in navBarLayout.moreTabs },
    modes = listOf(MoreEntry.DownloadedOnly, MoreEntry.Incognito),
    list = buildList {
        add(MoreEntry.Settings)
        if (isDebug) {
            add(MoreEntry.DebugAppUpdatePreview)
            add(MoreEntry.DebugUpdatedChangelogPreview)
        }
    },
)

/** The first of [columnOptions] whose columns are at least [tileWidth] wide, or the last one. */
internal fun resolveMoreColumns(
    columnOptions: List<Int>,
    availableWidth: Float,
    spacing: Float,
    tileWidth: Float,
): Int = columnOptions.firstOrNull { (availableWidth - spacing * (it - 1)) / it >= tileWidth } ?: columnOptions.last()
