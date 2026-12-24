package eu.kanade.tachiyomi.ui.download.manga

import eu.kanade.tachiyomi.data.download.manga.model.MangaDownload

/**
 * A queued download in the manga download queue. Identity is the chapter, so a refreshed queue
 * keeps stable list keys.
 */
class MangaDownloadItem(
    val download: MangaDownload,
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        return other is MangaDownloadItem && download.chapter.id == other.download.chapter.id
    }

    override fun hashCode(): Int = download.chapter.id.hashCode()
}
