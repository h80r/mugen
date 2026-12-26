package eu.kanade.presentation.tutorial

import androidx.compose.ui.geometry.Rect
import eu.kanade.tachiyomi.ui.browse.BrowseTab
import eu.kanade.tachiyomi.ui.home.HomeHubTab
import eu.kanade.tachiyomi.ui.library.anime.AnimeLibraryTab
import eu.kanade.tachiyomi.ui.more.MoreTab
import io.kotest.matchers.shouldBe
import org.junit.jupiter.api.Test

class CoachMarkStateTest {

    private val sources = Rect(0f, 0f, 10f, 10f)
    private val more = Rect(20f, 0f, 30f, 10f)

    private val state = CoachMarkState().apply {
        updateAnchor(TipAnchor.BROWSE_TAB, sources)
        updateAnchor(TipAnchor.MORE_TAB, more)
    }

    @Test
    fun `tip points at the tab while it is on the bar`() {
        state.boundsOf(TipAnchor.BROWSE_TAB) shouldBe sources
    }

    @Test
    fun `tip points at more when the tab is off the bar, even with stale bounds`() {
        state.anchorsInMore = setOf(TipAnchor.BROWSE_TAB)

        state.boundsOf(TipAnchor.BROWSE_TAB) shouldBe more
    }

    @Test
    fun `tabs map to their tips`() {
        tipAnchorOf(AnimeLibraryTab) shouldBe TipAnchor.LIBRARY_TAB
        tipAnchorOf(BrowseTab) shouldBe TipAnchor.BROWSE_TAB
        tipAnchorOf(MoreTab) shouldBe TipAnchor.MORE_TAB
        tipAnchorOf(HomeHubTab) shouldBe null
    }
}
