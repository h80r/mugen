package eu.kanade.domain.entries.manga.model

import eu.kanade.tachiyomi.source.model.SManga
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import tachiyomi.domain.entries.manga.model.Manga

class MangaRatingPolicyTest {

    @Test
    fun `toDomainManga keeps unknown rating sentinel`() {
        val remote = remoteManga(rating = null)

        remote.toDomainManga(sourceId = 1L).rating shouldBe -1f
    }

    @Test
    fun `toSManga keeps unknown rating sentinel`() {
        val local = Manga.create().copy(
            id = 1L,
            source = 1L,
            url = "/manga",
            title = "Title",
            rating = -1f,
        )

        local.toSManga().rating shouldBe null
    }

    @Test
    fun `copyFrom keeps the best known rating between local and remote`() {
        val local = Manga.create().copy(
            id = 1L,
            source = 1L,
            url = "/manga",
            title = "Title",
            rating = 0.82f,
        )

        val remote = remoteManga(rating = SManga.Rating(75))

        local.copyFrom(remote).rating shouldBe 0.82f
    }

    @Test
    fun `copyFrom takes remote rating when local is unknown`() {
        val local = Manga.create().copy(
            id = 1L,
            source = 1L,
            url = "/manga",
            title = "Title",
            rating = -1f,
        )

        val remote = remoteManga(rating = SManga.Rating(86, votes = 120))

        local.copyFrom(remote).rating shouldBe 0.86f
    }

    @Test
    fun `rating survives the round trip through the source model`() {
        val local = Manga.create().copy(url = "/manga", title = "Title", rating = 0.82f)

        val remote = local.toSManga()

        remote.rating?.score shouldBe 82
        remote.toDomainManga(sourceId = 1L).rating shouldBe 0.82f
    }

    @Test
    fun `out of range source scores are clamped`() {
        remoteManga(rating = SManga.Rating(140)).toDomainManga(sourceId = 1L).rating shouldBe 1f
        remoteManga(rating = SManga.Rating(-5)).toDomainManga(sourceId = 1L).rating shouldBe 0f
    }

    private fun remoteManga(rating: SManga.Rating?): SManga {
        return SManga.create().apply {
            url = "/manga"
            title = "Title"
            this.rating = rating
        }
    }
}
