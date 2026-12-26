package eu.kanade.tachiyomi.ui.home.resume

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class LaunchResumeCardTest {

    @Test
    fun `a long drag dismisses the card to either side`() {
        resolveCardDismissDirection(offset = 200f, velocity = 0f, width = 400f) shouldBe 1
        resolveCardDismissDirection(offset = -200f, velocity = 0f, width = 400f) shouldBe -1
    }

    @Test
    fun `a short drag puts the card back unless it is a fling`() {
        resolveCardDismissDirection(offset = 40f, velocity = 100f, width = 400f) shouldBe 0
        resolveCardDismissDirection(offset = 40f, velocity = 2_000f, width = 400f) shouldBe 1
        resolveCardDismissDirection(offset = -40f, velocity = -2_000f, width = 400f) shouldBe -1
    }

    @Test
    fun `flinging back keeps the card`() {
        resolveCardDismissDirection(offset = 200f, velocity = -2_000f, width = 400f) shouldBe 0
        resolveCardDismissDirection(offset = 40f, velocity = -2_000f, width = 400f) shouldBe 0
    }
}
