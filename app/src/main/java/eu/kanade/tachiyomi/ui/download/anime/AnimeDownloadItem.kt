package eu.kanade.tachiyomi.ui.download.anime

import eu.kanade.tachiyomi.data.download.anime.model.AnimeDownload

/**
 * A queued download in the anime download queue. Identity is the episode, so a refreshed queue
 * keeps stable list keys.
 */
class AnimeDownloadItem(
    val download: AnimeDownload,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is AnimeDownloadItem && download.episode.id == other.download.episode.id
    }

    override fun hashCode(): Int = download.episode.id.hashCode()
}
