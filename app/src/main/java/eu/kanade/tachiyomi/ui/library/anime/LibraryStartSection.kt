package eu.kanade.tachiyomi.ui.library.anime

import eu.kanade.domain.ui.model.LibraryStartMediaType
import eu.kanade.tachiyomi.ui.history.HistoryContentTab
import eu.kanade.tachiyomi.ui.library.anime.AnimeLibraryTab.Section

/**
 * Section the library opens on when the app starts. An empty history counts as Manga, and a hidden
 * section gives way to the first visible one.
 *
 * @param lastSeen media type of the newest history entry; only used by [LibraryStartMediaType.LAST_SEEN].
 */
internal fun resolveLibraryStartSection(
    mediaType: LibraryStartMediaType,
    lastSeen: HistoryContentTab?,
    availableSections: List<Section>,
): Section {
    val wanted = when (mediaType) {
        LibraryStartMediaType.ANIME -> Section.Anime
        LibraryStartMediaType.MANGA -> Section.Manga
        LibraryStartMediaType.NOVEL -> Section.Novel
        LibraryStartMediaType.LAST_SEEN -> when (lastSeen) {
            HistoryContentTab.ANIME -> Section.Anime
            HistoryContentTab.NOVEL -> Section.Novel
            HistoryContentTab.MANGA, null -> Section.Manga
        }
    }
    return wanted.takeIf { it in availableSections }
        ?: availableSections.firstOrNull()
        ?: wanted
}
