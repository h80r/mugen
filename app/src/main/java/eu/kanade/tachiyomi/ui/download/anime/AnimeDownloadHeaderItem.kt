package eu.kanade.tachiyomi.ui.download.anime

/**
 * One source section of the anime download queue, with its queued items in queue order.
 */
data class AnimeDownloadHeaderItem(
    val id: Long,
    val name: String,
    val size: Int,
    val subItems: List<AnimeDownloadItem>,
)
