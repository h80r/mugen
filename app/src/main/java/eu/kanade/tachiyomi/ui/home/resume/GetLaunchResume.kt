package eu.kanade.tachiyomi.ui.home.resume

import eu.kanade.domain.ui.UiPreferences
import eu.kanade.tachiyomi.ui.history.HistoryContentTab
import eu.kanade.tachiyomi.ui.history.resolveLatestHistoryContentTab
import eu.kanade.tachiyomi.ui.novel.sortedByNovelReadingOrder
import kotlinx.coroutines.CancellationException
import logcat.LogPriority
import tachiyomi.core.common.util.lang.withIOContext
import tachiyomi.core.common.util.system.logcat
import tachiyomi.domain.entries.anime.interactor.GetAnime
import tachiyomi.domain.entries.manga.interactor.GetManga
import tachiyomi.domain.entries.novel.interactor.GetNovel
import tachiyomi.domain.history.anime.repository.AnimeHistoryRepository
import tachiyomi.domain.history.manga.repository.MangaHistoryRepository
import tachiyomi.domain.history.novel.repository.NovelHistoryRepository
import tachiyomi.domain.items.chapter.repository.ChapterRepository
import tachiyomi.domain.items.chapter.service.getChapterSort
import tachiyomi.domain.items.episode.repository.EpisodeRepository
import tachiyomi.domain.items.episode.service.getEpisodeSort
import tachiyomi.domain.items.novelchapter.repository.NovelChapterRepository
import uy.kohesive.injekt.Injekt
import uy.kohesive.injekt.api.get

/** The last title seen and what the launch card offers for it. */
internal data class LaunchResume(
    val media: HistoryContentTab,
    val entryId: Long,
    val title: String,
    /** Cover model understood by Coil. */
    val cover: Any,
    val target: ResumeTarget,
)

/** Finds what the launch card offers, looking only at the newest title of the visible media types. */
internal class GetLaunchResume(
    private val animeHistoryRepository: AnimeHistoryRepository = Injekt.get(),
    private val mangaHistoryRepository: MangaHistoryRepository = Injekt.get(),
    private val novelHistoryRepository: NovelHistoryRepository = Injekt.get(),
    private val episodeRepository: EpisodeRepository = Injekt.get(),
    private val chapterRepository: ChapterRepository = Injekt.get(),
    private val novelChapterRepository: NovelChapterRepository = Injekt.get(),
    private val getAnime: GetAnime = Injekt.get(),
    private val getManga: GetManga = Injekt.get(),
    private val getNovel: GetNovel = Injekt.get(),
    private val uiPreferences: UiPreferences = Injekt.get(),
) {

    suspend fun await(): LaunchResume? = withIOContext {
        try {
            val latest = resolveLatestHistoryContentTab(
                animeHistoryRepository = animeHistoryRepository,
                mangaHistoryRepository = mangaHistoryRepository,
                novelHistoryRepository = novelHistoryRepository,
                uiPreferences = uiPreferences,
            )
            when (latest) {
                HistoryContentTab.ANIME -> resolveAnime()
                HistoryContentTab.MANGA -> resolveManga()
                HistoryContentTab.NOVEL -> resolveNovel()
                null -> null
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // The card is a shortcut: failing to build it must never disturb the launch.
            logcat(LogPriority.ERROR, e) { "Failed to resolve the launch resume card" }
            null
        }
    }

    private suspend fun resolveAnime(): LaunchResume? {
        val history = animeHistoryRepository.getLastAnimeHistory() ?: return null
        val anime = getAnime.await(history.animeId) ?: return null
        val items = episodeRepository.getEpisodeByAnimeId(anime.id)
            .sortedWith(getEpisodeSort(anime, sortDescending = false))
            .map {
                ResumeItem(
                    id = it.id,
                    name = it.name,
                    number = it.episodeNumber.takeIf { _ -> it.isRecognizedNumber },
                    isFinished = it.seen,
                    scanlator = it.scanlator,
                )
            }
        val target = resolveResumeTarget(items, history.episodeId) ?: return null
        return LaunchResume(HistoryContentTab.ANIME, anime.id, history.title, history.coverData, target)
    }

    private suspend fun resolveManga(): LaunchResume? {
        val history = mangaHistoryRepository.getLastMangaHistory() ?: return null
        val manga = getManga.await(history.mangaId) ?: return null
        val shownIds = chapterRepository.getChapterByMangaId(manga.id, applyScanlatorFilter = true)
            .mapTo(HashSet()) { it.id }
        val items = chapterRepository.getChapterByMangaId(manga.id, applyScanlatorFilter = false)
            .sortedWith(getChapterSort(manga, sortDescending = false))
            .map {
                ResumeItem(
                    id = it.id,
                    name = it.name,
                    number = it.chapterNumber.takeIf { _ -> it.isRecognizedNumber },
                    isFinished = it.read,
                    scanlator = it.scanlator,
                    isFilteredOut = it.id !in shownIds,
                )
            }
        val target = resolveResumeTarget(items, history.chapterId) ?: return null
        return LaunchResume(HistoryContentTab.MANGA, manga.id, history.title, history.coverData, target)
    }

    private suspend fun resolveNovel(): LaunchResume? {
        val history = novelHistoryRepository.getLastNovelHistory() ?: return null
        val novel = getNovel.await(history.novelId) ?: return null
        val shownIds = novelChapterRepository.getChapterByNovelId(novel.id, applyScanlatorFilter = true)
            .mapTo(HashSet()) { it.id }
        val items = novelChapterRepository.getChapterByNovelId(novel.id, applyScanlatorFilter = false)
            // Novel sources disagree on listing oldest or newest first; this is the reader's order
            .sortedByNovelReadingOrder()
            .map {
                ResumeItem(
                    id = it.id,
                    name = it.name,
                    number = it.chapterNumber.takeIf { _ -> it.isRecognizedNumber },
                    isFinished = it.read,
                    scanlator = it.scanlator,
                    isFilteredOut = it.id !in shownIds,
                )
            }
        val target = resolveResumeTarget(items, history.chapterId) ?: return null
        return LaunchResume(HistoryContentTab.NOVEL, novel.id, history.title, history.coverData, target)
    }
}
