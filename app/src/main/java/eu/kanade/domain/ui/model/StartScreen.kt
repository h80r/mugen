package eu.kanade.domain.ui.model

import dev.icerock.moko.resources.StringResource
import eu.kanade.presentation.util.Tab
import eu.kanade.tachiyomi.ui.browse.BrowseTab
import eu.kanade.tachiyomi.ui.history.HistoriesTab
import eu.kanade.tachiyomi.ui.home.HomeHubTab
import eu.kanade.tachiyomi.ui.library.anime.AnimeLibraryTab
import eu.kanade.tachiyomi.ui.updates.UpdatesTab
import tachiyomi.i18n.MR
import tachiyomi.i18n.aniyomi.AYMR

/** Names are persisted: HOME and BROWSE predate the Explore and Sources labels. */
enum class StartScreen(val titleRes: StringResource, val tab: Tab) {
    TITLES(AYMR.strings.label_titles, AnimeLibraryTab),
    HOME(AYMR.strings.tab_explore, HomeHubTab),
    UPDATES(MR.strings.label_recent_updates, UpdatesTab),
    HISTORY(MR.strings.label_recent_manga, HistoriesTab),
    BROWSE(MR.strings.label_sources, BrowseTab),
}
