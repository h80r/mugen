package eu.kanade.tachiyomi.ui.home.resume

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class ResumeTargetTest {

    @Test
    fun `an unfinished item is continued`() {
        val items = listOf(item(11, finished = true), item(12), item(13))

        resolveResumeTarget(items, 12) shouldBe ResumeTarget(items[1], ResumeAction.CONTINUE)
    }

    @Test
    fun `a finished item starts the next one`() {
        val items = listOf(item(12, finished = true), item(13), item(14))

        resolveResumeTarget(items, 12) shouldBe ResumeTarget(items[1], ResumeAction.START)
    }

    @Test
    fun `a finished item without a next one offers nothing`() {
        // Chapter 11 was skipped, but it comes before the last one seen.
        resolveResumeTarget(listOf(item(11), item(12, finished = true)), 12) shouldBe null
    }

    @Test
    fun `a next item already finished is skipped`() {
        val items = listOf(item(12, finished = true), item(13, finished = true), item(14))

        resolveResumeTarget(items, 12) shouldBe ResumeTarget(items[2], ResumeAction.START)
        resolveResumeTarget(items.take(2), 12) shouldBe null
    }

    @Test
    fun `an item that no longer exists offers nothing`() {
        resolveResumeTarget(listOf(item(13)), 12) shouldBe null
        resolveResumeTarget(emptyList(), 12) shouldBe null
    }

    @Test
    fun `filtered scanlators are never the next one but can still be continued`() {
        val filtered = item(13).copy(isFilteredOut = true)
        val items = listOf(item(12, finished = true), filtered, item(14))

        resolveResumeTarget(items, 12) shouldBe ResumeTarget(items[2], ResumeAction.START)
        resolveResumeTarget(items, 13) shouldBe ResumeTarget(filtered, ResumeAction.CONTINUE)
    }

    @Test
    fun `another release of the finished chapter is not the next one`() {
        val items = listOf(
            item(1, finished = true).copy(number = 12.0, scanlator = "A"),
            item(2).copy(number = 12.0, scanlator = "B"),
            item(3).copy(number = 13.0, scanlator = "B"),
        )

        resolveResumeTarget(items, 1) shouldBe ResumeTarget(items[2], ResumeAction.START)
    }

    @Test
    fun `chapters sharing a number or without one still follow each other`() {
        // Numbering that restarts on each volume, all from the same source
        val restarted = listOf(item(1, finished = true).copy(number = 1.0), item(2).copy(number = 1.0))
        val unnumbered = listOf(
            item(1, finished = true).copy(number = null, scanlator = "A"),
            item(2).copy(number = null, scanlator = "B"),
        )

        resolveResumeTarget(restarted, 1) shouldBe ResumeTarget(restarted[1], ResumeAction.START)
        resolveResumeTarget(unnumbered, 1) shouldBe ResumeTarget(unnumbered[1], ResumeAction.START)
    }

    private fun item(id: Long, finished: Boolean = false) = ResumeItem(
        id = id,
        name = "Item $id",
        number = id.toDouble(),
        isFinished = finished,
    )
}
