package eu.kanade.tachiyomi.ui.home.resume

import eu.kanade.domain.ui.UiPreferences
import eu.kanade.tachiyomi.test.PersistingPreferenceStore
import eu.kanade.tachiyomi.ui.history.HistoryContentTab
import io.kotest.matchers.shouldBe
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import tachiyomi.domain.entries.anime.interactor.GetAnime
import tachiyomi.domain.entries.anime.model.Anime
import tachiyomi.domain.entries.manga.interactor.GetManga
import tachiyomi.domain.entries.manga.model.Manga
import tachiyomi.domain.entries.novel.interactor.GetNovel
import tachiyomi.domain.entries.novel.model.Novel
import tachiyomi.domain.history.anime.model.AnimeHistoryWithRelations
import tachiyomi.domain.history.anime.repository.AnimeHistoryRepository
import tachiyomi.domain.history.manga.model.MangaHistoryWithRelations
import tachiyomi.domain.history.manga.repository.MangaHistoryRepository
import tachiyomi.domain.history.novel.model.NovelHistoryWithRelations
import tachiyomi.domain.history.novel.repository.NovelHistoryRepository
import tachiyomi.domain.items.chapter.model.Chapter
import tachiyomi.domain.items.chapter.repository.ChapterRepository
import tachiyomi.domain.items.episode.model.Episode
import tachiyomi.domain.items.episode.repository.EpisodeRepository
import tachiyomi.domain.items.novelchapter.model.NovelChapter
import tachiyomi.domain.items.novelchapter.repository.NovelChapterRepository
import java.util.Date

class GetLaunchResumeTest {

    private val animeHistory = mockk<AnimeHistoryRepository>()
    private val mangaHistory = mockk<MangaHistoryRepository>()
    private val novelHistory = mockk<NovelHistoryRepository>()
    private val episodes = mockk<EpisodeRepository>()
    private val chapters = mockk<ChapterRepository>()
    private val novelChapters = mockk<NovelChapterRepository>()
    private val getAnime = mockk<GetAnime>()
    private val getManga = mockk<GetManga>()
    private val getNovel = mockk<GetNovel>()
    private val uiPreferences = UiPreferences(PersistingPreferenceStore())

    private val getLaunchResume = GetLaunchResume(
        animeHistory, mangaHistory, novelHistory, episodes, chapters, novelChapters,
        getAnime, getManga, getNovel, uiPreferences,
    )

    @BeforeEach
    fun setup() {
        lastSeen()
        coEvery { getAnime.await(1) } returns Anime.create().copy(id = 1)
        coEvery { getManga.await(1) } returns Manga.create().copy(id = 1)
        coEvery { getNovel.await(1) } returns Novel.create().copy(id = 1)
        // Source order: 0 is the newest, so reading order is the reverse.
        coEvery { episodes.getEpisodeByAnimeId(1) } returns listOf(
            Episode.create().copy(id = 13, episodeNumber = 13.0, sourceOrder = 0),
            Episode.create().copy(id = 12, episodeNumber = 12.0, sourceOrder = 1, seen = true),
        )
        val mangaChapters = listOf(
            Chapter.create().copy(id = 13, chapterNumber = 13.0, sourceOrder = 0),
            Chapter.create().copy(id = 12, chapterNumber = 12.0, sourceOrder = 1),
        )
        coEvery { chapters.getChapterByMangaId(1, any()) } returns mangaChapters
        coEvery { novelChapters.getChapterByNovelId(1, false) } returns listOf(
            NovelChapter.create().copy(id = 14, chapterNumber = 14.0, sourceOrder = 0),
            NovelChapter.create().copy(id = 13, chapterNumber = 13.0, sourceOrder = 1),
            NovelChapter.create().copy(id = 12, chapterNumber = 12.0, sourceOrder = 2, read = true),
        )
        coEvery { novelChapters.getChapterByNovelId(1, true) } returns listOf(
            NovelChapter.create().copy(id = 14, chapterNumber = 14.0, sourceOrder = 0),
        )
    }

    @Test
    fun `no history offers nothing`() {
        resolve() shouldBe null
    }

    @Test
    fun `the newest title wins, whatever its media type`() {
        lastSeen(anime = 3_000, manga = 2_000, novel = 1_000)
        resolve() shouldBe Triple(HistoryContentTab.ANIME, 13L, ResumeAction.START)

        lastSeen(anime = 1_000, manga = 3_000, novel = 2_000)
        resolve() shouldBe Triple(HistoryContentTab.MANGA, 12L, ResumeAction.CONTINUE)
    }

    @Test
    fun `novels skip chapters hidden by the scanlator filter`() {
        lastSeen(novel = 1_000)
        resolve() shouldBe Triple(HistoryContentTab.NOVEL, 14L, ResumeAction.START)
    }

    @Test
    fun `novels follow the chapter number when the source lists the oldest first`() {
        lastSeen(novel = 1_000)
        coEvery { novelChapters.getChapterByNovelId(1, any()) } returns listOf(
            NovelChapter.create().copy(id = 11, chapterNumber = 11.0, sourceOrder = 0),
            NovelChapter.create().copy(id = 12, chapterNumber = 12.0, sourceOrder = 1, read = true),
            NovelChapter.create().copy(id = 13, chapterNumber = 13.0, sourceOrder = 2),
        )
        resolve() shouldBe Triple(HistoryContentTab.NOVEL, 13L, ResumeAction.START)
    }

    @Test
    fun `hidden media types are ignored`() {
        lastSeen(anime = 3_000, manga = 2_000)
        uiPreferences.showAnimeSection().set(false)
        resolve() shouldBe Triple(HistoryContentTab.MANGA, 12L, ResumeAction.CONTINUE)

        uiPreferences.showMangaSection().set(false)
        resolve() shouldBe null
    }

    @Test
    fun `a title removed from the database offers nothing`() {
        lastSeen(manga = 1_000)
        coEvery { getManga.await(1) } returns null
        resolve() shouldBe null
    }

    @Test
    fun `it does not fall back to an older title`() {
        lastSeen(anime = 3_000, manga = 2_000)
        coEvery { episodes.getEpisodeByAnimeId(1) } returns listOf(Episode.create().copy(id = 12, seen = true))
        resolve() shouldBe null
    }

    @Test
    fun `the order chosen for the title decides which one is next`() {
        lastSeen(manga = 1_000)
        coEvery { chapters.getChapterByMangaId(1, any()) } returns listOf(
            Chapter.create().copy(id = 20, chapterNumber = 20.0, sourceOrder = 0),
            Chapter.create().copy(id = 12, chapterNumber = 12.0, sourceOrder = 1, read = true),
            Chapter.create().copy(id = 13, chapterNumber = 13.0, sourceOrder = 2),
        )
        resolve() shouldBe Triple(HistoryContentTab.MANGA, 20L, ResumeAction.START)

        coEvery { getManga.await(1) } returns
            Manga.create().copy(id = 1, chapterFlags = Manga.CHAPTER_SORTING_NUMBER)
        resolve() shouldBe Triple(HistoryContentTab.MANGA, 13L, ResumeAction.START)
    }

    @Test
    fun `a database failure offers nothing instead of crashing`() {
        coEvery { mangaHistory.getLastMangaHistory() } throws IllegalStateException("broken")
        resolve() shouldBe null
    }

    private fun resolve() = runBlocking {
        getLaunchResume.await()?.let { Triple(it.media, it.target.item.id, it.target.action) }
    }

    /** Sets when item 12 of each media type was last seen; null means never. */
    private fun lastSeen(anime: Long? = null, manga: Long? = null, novel: Long? = null) {
        coEvery { animeHistory.getLastAnimeHistory() } returns anime?.let {
            AnimeHistoryWithRelations(1, 12, 1, "Anime", 12.0, Date(it), mockk())
        }
        coEvery { mangaHistory.getLastMangaHistory() } returns manga?.let {
            MangaHistoryWithRelations(1, 12, 1, "Manga", 12.0, Date(it), 0, mockk())
        }
        coEvery { novelHistory.getLastNovelHistory() } returns novel?.let {
            NovelHistoryWithRelations(1, 12, 1, "Novel", 12.0, Date(it), 0, mockk())
        }
    }
}
