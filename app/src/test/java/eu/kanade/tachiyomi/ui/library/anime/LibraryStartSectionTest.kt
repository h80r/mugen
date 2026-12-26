package eu.kanade.tachiyomi.ui.library.anime

import eu.kanade.domain.ui.model.LibraryStartMediaType
import eu.kanade.tachiyomi.ui.history.HistoryContentTab
import eu.kanade.tachiyomi.ui.library.anime.AnimeLibraryTab.Section
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class LibraryStartSectionTest {

    private val all = Section.entries.toList()

    private fun resolve(
        mediaType: LibraryStartMediaType,
        lastSeen: HistoryContentTab? = null,
        available: List<Section> = all,
    ) = resolveLibraryStartSection(mediaType, lastSeen, available)

    @Test
    fun `a fixed media type ignores the history`() {
        resolve(LibraryStartMediaType.ANIME, HistoryContentTab.NOVEL) shouldBe Section.Anime
        resolve(LibraryStartMediaType.MANGA, HistoryContentTab.NOVEL) shouldBe Section.Manga
        resolve(LibraryStartMediaType.NOVEL, HistoryContentTab.ANIME) shouldBe Section.Novel
    }

    @Test
    fun `last seen follows the newest history entry`() {
        resolve(LibraryStartMediaType.LAST_SEEN, HistoryContentTab.ANIME) shouldBe Section.Anime
        resolve(LibraryStartMediaType.LAST_SEEN, HistoryContentTab.MANGA) shouldBe Section.Manga
        resolve(LibraryStartMediaType.LAST_SEEN, HistoryContentTab.NOVEL) shouldBe Section.Novel
    }

    @Test
    fun `last seen with an empty history opens manga`() {
        resolve(LibraryStartMediaType.LAST_SEEN) shouldBe Section.Manga
    }

    @Test
    fun `a hidden media type gives way to the first visible one`() {
        resolve(LibraryStartMediaType.MANGA, available = listOf(Section.Anime, Section.Novel)) shouldBe Section.Anime
        resolve(LibraryStartMediaType.ANIME, available = listOf(Section.Novel)) shouldBe Section.Novel
        resolve(LibraryStartMediaType.LAST_SEEN, available = listOf(Section.Novel)) shouldBe Section.Novel
    }
}
