package eu.kanade.tachiyomi.ui.download

import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class DownloadQueueStateTest {

    private val empty = DownloadQueueStatus(isRunning = false, size = 0)
    private val idleNovel = DownloadQueueStatus(isRunning = true, size = 0)

    @Test
    fun `empty queues are stopped even though the novel one reports itself as running`() {
        resolveDownloadQueueState(listOf(empty, empty, idleNovel)) shouldBe DownloadQueueState.Stopped
    }

    @Test
    fun `novels alone count`() {
        resolveDownloadQueueState(listOf(empty, empty, DownloadQueueStatus(true, 3))) shouldBe
            DownloadQueueState.Downloading(3)
    }

    @Test
    fun `an empty running queue does not hide that the others are paused`() {
        resolveDownloadQueueState(listOf(DownloadQueueStatus(false, 2), empty, idleNovel)) shouldBe
            DownloadQueueState.Paused(2)
    }

    @Test
    fun `the three queues are added up`() {
        val queues = listOf(1, 2, 4).map { DownloadQueueStatus(isRunning = it == 2, size = it) }
        resolveDownloadQueueState(queues) shouldBe DownloadQueueState.Downloading(7)
    }
}
