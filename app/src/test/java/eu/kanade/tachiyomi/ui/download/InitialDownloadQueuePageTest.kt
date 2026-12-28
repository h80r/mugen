package eu.kanade.tachiyomi.ui.download

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class InitialDownloadQueuePageTest {

    @Test
    fun `opens on the first tab with pending downloads`() {
        val tabs = downloadQueueTabs()

        initialDownloadQueuePage(tabs, setOf(DownloadQueueTab.MANGA, DownloadQueueTab.NOVEL)) shouldBe 1
        initialDownloadQueuePage(tabs, setOf(DownloadQueueTab.NOVEL)) shouldBe 2
    }

    @Test
    fun `opens on the first tab when nothing is queued or the section is hidden`() {
        initialDownloadQueuePage(downloadQueueTabs(), emptySet()) shouldBe 0
        initialDownloadQueuePage(
            downloadQueueTabs(showAnimeSection = false),
            setOf(DownloadQueueTab.ANIME),
        ) shouldBe 0
    }
}
