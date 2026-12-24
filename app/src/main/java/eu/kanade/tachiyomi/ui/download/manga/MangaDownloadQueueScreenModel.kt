package eu.kanade.tachiyomi.ui.download.manga

import cafe.adriel.voyager.core.model.ScreenModel
import cafe.adriel.voyager.core.model.screenModelScope
import eu.kanade.tachiyomi.data.download.manga.MangaDownloadManager
import eu.kanade.tachiyomi.data.download.manga.model.MangaDownload
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get

class MangaDownloadQueueScreenModel(
    private val downloadManager: MangaDownloadManager = Injekt.get(),
) : ScreenModel {

    private val _state = MutableStateFlow(emptyList<MangaDownloadHeaderItem>())
    val state = _state.asStateFlow()

    init {
        screenModelScope.launch {
            downloadManager.queueState
                .map { downloads ->
                    downloads
                        .groupBy { it.source }
                        .map { entry ->
                            MangaDownloadHeaderItem(
                                id = entry.key.id,
                                name = entry.key.name,
                                size = entry.value.size,
                                subItems = entry.value.map(::MangaDownloadItem),
                            )
                        }
                }
                .collect { newList -> _state.update { newList } }
        }
    }

    override fun onDispose() {
        downloadManager.clearCompletedDownloads()
    }

    val isDownloaderRunning = downloadManager.isDownloaderRunning
        .stateIn(screenModelScope, SharingStarted.WhileSubscribed(5000), false)

    fun startDownloads() {
        downloadManager.startDownloads()
    }

    fun pauseDownloads() {
        downloadManager.pauseDownloads()
    }

    fun clearQueue() {
        downloadManager.clearQueue()
    }

    fun reorder(downloads: List<MangaDownload>) {
        downloadManager.reorderQueue(downloads)
    }

    fun cancel(downloads: List<MangaDownload>) {
        downloadManager.cancelQueuedDownloads(downloads)
    }

    /**
     * Sorts the queue inside each source section by [selector], keeping the section order.
     */
    fun <R : Comparable<R>> reorderQueue(
        selector: (MangaDownloadItem) -> R,
        reverse: Boolean = false,
    ) {
        val newDownloads = _state.value.flatMap { header ->
            val sorted = header.subItems.sortedBy(selector)
            (if (reverse) sorted.asReversed() else sorted).map { it.download }
        }
        if (newDownloads.isNotEmpty()) reorder(newDownloads)
    }
}
