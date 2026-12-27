package eu.kanade.tachiyomi.ui.library.anime

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class AuroraCategorySwipeTest {

    @Test
    fun `coerceAuroraLibraryCategoryIndex returns 0 for empty categories`() {
        coerceAuroraLibraryCategoryIndex(requestedIndex = 0, categoryCount = 0) shouldBe 0
        coerceAuroraLibraryCategoryIndex(requestedIndex = 5, categoryCount = 0) shouldBe 0
    }

    @Test
    fun `coerceAuroraLibraryCategoryIndex clamps negative index to 0`() {
        coerceAuroraLibraryCategoryIndex(requestedIndex = -1, categoryCount = 3) shouldBe 0
    }

    @Test
    fun `coerceAuroraLibraryCategoryIndex clamps index above max`() {
        coerceAuroraLibraryCategoryIndex(requestedIndex = 10, categoryCount = 3) shouldBe 2
    }

    @Test
    fun `coerceAuroraLibraryCategoryIndex passes through valid index`() {
        coerceAuroraLibraryCategoryIndex(requestedIndex = 1, categoryCount = 3) shouldBe 1
    }

    private fun swipe(forward: Boolean, category: Int, categories: Int, section: Int = 1) =
        resolveAuroraLibrarySwipeTarget(
            forward = forward,
            categoryIndex = category,
            categoryCount = categories,
            sectionIndex = section,
            sectionCount = 3,
        )

    @Test
    fun `middle category moves to the adjacent category`() {
        swipe(forward = true, category = 1, categories = 3) shouldBe AuroraLibrarySwipeTarget.Category(2)
        swipe(forward = false, category = 1, categories = 3) shouldBe AuroraLibrarySwipeTarget.Category(0)
    }

    @Test
    fun `last category hands off forward only`() {
        swipe(forward = true, category = 2, categories = 3) shouldBe AuroraLibrarySwipeTarget.Section(2)
        swipe(forward = false, category = 2, categories = 3) shouldBe AuroraLibrarySwipeTarget.Category(1)
    }

    @Test
    fun `first category hands off backward only`() {
        swipe(forward = false, category = 0, categories = 3) shouldBe AuroraLibrarySwipeTarget.Section(0)
        swipe(forward = true, category = 0, categories = 3) shouldBe AuroraLibrarySwipeTarget.Category(1)
    }

    @Test
    fun `section with no or one category always hands off`() {
        for (categories in 0..1) {
            swipe(forward = true, category = 0, categories = categories) shouldBe AuroraLibrarySwipeTarget.Section(2)
            swipe(forward = false, category = 0, categories = categories) shouldBe AuroraLibrarySwipeTarget.Section(0)
        }
    }

    @Test
    fun `outer edges of the first and last section lead nowhere`() {
        swipe(forward = false, category = 0, categories = 3, section = 0) shouldBe AuroraLibrarySwipeTarget.None
        swipe(forward = true, category = 2, categories = 3, section = 2) shouldBe AuroraLibrarySwipeTarget.None
        swipe(forward = true, category = 0, categories = 0, section = 2) shouldBe AuroraLibrarySwipeTarget.None
    }

    @Test
    fun `entering a section opens the category nearest to the previous one`() {
        resolveAuroraLibraryEntryCategoryIndex(forward = true, categoryCount = 3) shouldBe 0
        resolveAuroraLibraryEntryCategoryIndex(forward = false, categoryCount = 3) shouldBe 2
        resolveAuroraLibraryEntryCategoryIndex(forward = false, categoryCount = 0) shouldBe 0
    }

    @Test
    fun `flick settles in its direction and a slow release on the nearest section`() {
        fun settle(position: Float, velocity: Float) =
            resolveAuroraLibraryFlingSection(position, forwardVelocity = velocity, minFlingVelocity = 100f)

        settle(1.2f, 500f) shouldBe 2
        settle(0.8f, -500f) shouldBe 0
        settle(1.2f, -500f) shouldBe 1
        settle(1.2f, 0f) shouldBe 1
        settle(1.7f, 0f) shouldBe 2
    }
}
