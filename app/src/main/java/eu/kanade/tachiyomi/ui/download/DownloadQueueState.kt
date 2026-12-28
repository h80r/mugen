package eu.kanade.tachiyomi.ui.download

import androidx.compose.runtime.Composable
import eu.kanade.tachiyomi.data.download.anime.AnimeDownloadManager
import eu.kanade.tachiyomi.data.download.manga.MangaDownloadManager
import eu.kanade.tachiyomi.data.download.novel.NovelDownloadQueueManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import tachiyomi.i18n.aniyomi.AYMR
import tachiyomi.presentation.core.i18n.stringResource
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get

/** The anime, manga and novel download queues seen as one. */
sealed interface DownloadQueueState {
    val pending: Int

    data object Stopped : DownloadQueueState {
        override val pending = 0
    }
    data class Paused(override val pending: Int) : DownloadQueueState
    data class Downloading(override val pending: Int) : DownloadQueueState
}

internal data class DownloadQueueStatus(val isRunning: Boolean, val size: Int)

/** Only queues with items count as running: the novel queue reports itself as running while empty. */
internal fun resolveDownloadQueueState(queues: List<DownloadQueueStatus>): DownloadQueueState {
    val pending = queues.sumOf { it.size }
    return when {
        pending == 0 -> DownloadQueueState.Stopped
        queues.any { it.isRunning && it.size > 0 } -> DownloadQueueState.Downloading(pending)
        else -> DownloadQueueState.Paused(pending)
    }
}

internal fun downloadQueueStateFlow(
    animeManager: AnimeDownloadManager = Injekt.get(),
    mangaManager: MangaDownloadManager = Injekt.get(),
): Flow<DownloadQueueState> = combine(
    combine(animeManager.isDownloaderRunning, animeManager.queueState) { isRunning, queue ->
        DownloadQueueStatus(isRunning, queue.size)
    },
    combine(mangaManager.isDownloaderRunning, mangaManager.queueState) { isRunning, queue ->
        DownloadQueueStatus(isRunning, queue.size)
    },
    NovelDownloadQueueManager.state,
) { anime, manga, novel ->
    resolveDownloadQueueState(listOf(anime, manga, DownloadQueueStatus(novel.isRunning, novel.queueCount)))
}.distinctUntilChanged()

/** "Downloads, 3 pending", or "Downloads, Paused, 3 pending". */
@Composable
internal fun DownloadQueueState.description(): String = listOfNotNull(
    stringResource(AYMR.strings.aurora_downloads),
    stringResource(AYMR.strings.aurora_download_paused).takeIf { this is DownloadQueueState.Paused },
    stringResource(AYMR.strings.aurora_download_pending, pending).takeIf { pending > 0 },
).joinToString()
