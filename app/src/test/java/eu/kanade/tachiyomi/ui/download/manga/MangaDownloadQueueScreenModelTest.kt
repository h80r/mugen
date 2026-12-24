package eu.kanade.tachiyomi.ui.download.manga

import eu.kanade.tachiyomi.data.download.engine.DownloadSection
import eu.kanade.tachiyomi.data.download.manga.MangaDownloadManager
import eu.kanade.tachiyomi.data.download.manga.model.MangaDownload
import eu.kanade.tachiyomi.source.online.HttpSource
import eu.kanade.tachiyomi.ui.download.DownloadQueueUiModel
import io.kotest.matchers.shouldBe
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import tachiyomi.domain.entries.manga.model.Manga
import tachiyomi.domain.items.chapter.model.Chapter

/**
 * Shape/contract tests for the manga download queue UI layer
 * after migration to Compose.
 */
class MangaDownloadQueueScreenModelTest {

    @BeforeEach
    fun setUp() {
        Dispatchers.setMain(Dispatchers.Unconfined)
    }

    @AfterEach
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `sorting reorders the queue within each source and keeps source order`() {
        val sourceA = source(1L, "A")
        val sourceB = source(2L, "B")
        val queue = listOf(
            download(sourceA, chapterId = 1L, name = "c"),
            download(sourceA, chapterId = 2L, name = "a"),
            download(sourceB, chapterId = 3L, name = "z"),
            download(sourceB, chapterId = 4L, name = "y"),
            download(sourceA, chapterId = 5L, name = "b"),
        )
        val manager = mockk<MangaDownloadManager>(relaxed = true)
        every { manager.queueState } returns MutableStateFlow(queue)
        every { manager.isDownloaderRunning } returns MutableStateFlow(false)
        val reordered = slot<List<MangaDownload>>()
        every { manager.reorderQueue(capture(reordered)) } returns Unit

        val model = MangaDownloadQueueScreenModel(manager)
        model.reorderQueue({ it.download.chapter.name })
        reordered.captured.map { it.chapter.id } shouldBe listOf(2L, 5L, 1L, 4L, 3L)

        model.reorderQueue({ it.download.chapter.name }, reverse = true)
        reordered.captured.map { it.chapter.id } shouldBe listOf(1L, 5L, 2L, 3L, 4L)
        verify(exactly = 2) { manager.reorderQueue(any()) }
    }

    private fun source(id: Long, name: String): HttpSource = mockk {
        every { this@mockk.id } returns id
        every { this@mockk.name } returns name
    }

    private fun download(source: HttpSource, chapterId: Long, name: String) = MangaDownload(
        source = source,
        manga = Manga.create().copy(id = source.id, source = source.id, title = "Manga ${source.id}"),
        chapter = Chapter.create().copy(id = chapterId, mangaId = source.id, name = name),
    )

    @Test
    fun `queue status enum values are preserved after migration`() {
        DownloadQueueUiModel.QueueStatus.IDLE.name shouldBe "IDLE"
        DownloadQueueUiModel.QueueStatus.QUEUED.name shouldBe "QUEUED"
        DownloadQueueUiModel.QueueStatus.DOWNLOADING.name shouldBe "DOWNLOADING"
        DownloadQueueUiModel.QueueStatus.DOWNLOADED.name shouldBe "DOWNLOADED"
        DownloadQueueUiModel.QueueStatus.FAILED.name shouldBe "FAILED"
    }

    @Test
    fun `manga section header maps correctly`() {
        val header = DownloadQueueUiModel.SectionHeader(
            section = DownloadSection.MANGA,
            title = "MangaSource",
            count = 15,
        )
        header.section shouldBe DownloadSection.MANGA
        header.title shouldBe "MangaSource"
        header.count shouldBe 15
    }

    @Test
    fun `manga ui item preserves chapter metadata`() {
        val item = eu.kanade.tachiyomi.ui.download.DownloadQueueUiItem(
            section = DownloadSection.MANGA,
            itemId = "ch_42",
            title = "Chapter 42",
            subtitle = "My Manga",
            description = "12 pages",
            progressFraction = 0.5f,
            progressText = "6/12",
            status = DownloadQueueUiModel.QueueStatus.DOWNLOADING,
        )
        item.section shouldBe DownloadSection.MANGA
        item.itemId shouldBe "ch_42"
        item.title shouldBe "Chapter 42"
        item.description shouldBe "12 pages"
        item.progressFraction shouldBe 0.5f
        item.progressText shouldBe "6/12"
        item.status shouldBe DownloadQueueUiModel.QueueStatus.DOWNLOADING
    }

    @Test
    fun `manga section accent distinct from other sections`() {
        DownloadSection.MANGA.accentHex shouldNotBe DownloadSection.ANIME.accentHex
        DownloadSection.MANGA.accentHex shouldNotBe DownloadSection.NOVEL.accentHex
    }

    private infix fun String.shouldNotBe(other: String) {
        kotlin.test.assertNotEquals(other, this)
    }
}
