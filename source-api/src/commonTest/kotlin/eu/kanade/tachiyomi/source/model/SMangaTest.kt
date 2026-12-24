package eu.kanade.tachiyomi.source.model

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.parallel.Execution
import org.junit.jupiter.api.parallel.ExecutionMode

@Execution(ExecutionMode.CONCURRENT)
class SMangaTest {

    @Test
    fun `getGenres splits by multiple delimiters and trims values`() {
        val manga = SManga.create().apply {
            genre = " Action;Drama|Fantasy/School,Romance\nMystery  "
        }

        manga.getGenres() shouldBe listOf(
            "Action",
            "Drama",
            "Fantasy",
            "School",
            "Romance",
            "Mystery",
        )
    }

    @Test
    fun `getGenres removes duplicates case-insensitively and empty values`() {
        val manga = SManga.create().apply {
            genre = "Action, action,  ;, ACTION |  "
        }

        manga.getGenres() shouldBe listOf("Action")
    }

    // Extensions resolve these by exact JVM signature; a mismatch crashes with NoSuchMethodError.
    @Test
    fun `rating keeps the binary signature extensions link against`() {
        val rating = SManga.Rating::class.java

        SManga::class.java.getMethod("getRating").returnType shouldBe rating
        SManga::class.java.getMethod("setRating", rating).returnType shouldBe Void.TYPE
        rating.getConstructor(Int::class.javaPrimitiveType, Int::class.javaObjectType)
        rating.getMethod("getScore").returnType shouldBe Int::class.javaPrimitiveType
        rating.getMethod("getVotes").returnType shouldBe Int::class.javaObjectType
    }

    @Test
    fun `copy keeps the rating`() {
        val manga = SManga.create().apply {
            url = "/manga"
            title = "Title"
            rating = SManga.Rating(score = 86, votes = 120)
        }

        val copy = manga.copy()

        copy.rating?.score shouldBe 86
        copy.rating?.votes shouldBe 120
    }
}
