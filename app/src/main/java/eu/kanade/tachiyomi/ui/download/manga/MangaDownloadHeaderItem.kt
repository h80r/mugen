package eu.kanade.tachiyomi.ui.download.manga

/**
 * One source section of the manga download queue, with its queued items in queue order.
 */
data class MangaDownloadHeaderItem(
    val id: Long,
    val name: String,
    val size: Int,
    val subItems: List<MangaDownloadItem>,
)
