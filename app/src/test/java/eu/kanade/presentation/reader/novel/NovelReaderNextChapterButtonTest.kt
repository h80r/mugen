package eu.kanade.presentation.reader.novel

import androidx.compose.foundation.lazy.LazyListItemInfo
import androidx.compose.foundation.lazy.LazyListLayoutInfo
import androidx.compose.ui.graphics.Color
import eu.kanade.presentation.entries.components.aurora.AuroraHeroCtaMode
import eu.kanade.presentation.theme.AuroraColors
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class NovelReaderNextChapterButtonTest {

    @Test
    fun `button needs a next chapter and loaded content`() {
        assertTrue(shouldShowNextChapterButton(nextChapterId = 2L, contentItemsCount = 10))
        assertFalse(shouldShowNextChapterButton(nextChapterId = null, contentItemsCount = 10))
        assertFalse(shouldShowNextChapterButton(nextChapterId = 2L, contentItemsCount = 0))
    }

    @Test
    fun `chapter ends when its last block is fully visible even with the button below the fold`() {
        val layout = layoutInfo(totalItems = 4, FakeItem(1, 0, 600), FakeItem(2, 600, 380))

        assertFalse(resolveCanScrollChapterForward(true, layout, contentItemsCount = 3))
        assertEquals(
            2 to 3,
            resolveNativeScrollProgressForTracking(
                firstVisibleItemIndex = 1,
                textBlocksCount = 3,
                canScrollForward = resolveCanScrollChapterForward(true, layout, contentItemsCount = 3),
            ),
        )
    }

    @Test
    fun `chapter does not end while its last block overflows the viewport or its padding`() {
        assertTrue(
            resolveCanScrollChapterForward(true, layoutInfo(4, FakeItem(2, 0, 2000)), contentItemsCount = 3),
        )
        assertTrue(
            resolveCanScrollChapterForward(true, layoutInfo(4, FakeItem(2, 0, 981)), contentItemsCount = 3),
        )
    }

    @Test
    fun `chapter does not end while its last block is still off screen`() {
        val layout = layoutInfo(totalItems = 4, FakeItem(0, 0, 600), FakeItem(1, 600, 600))

        assertTrue(resolveCanScrollChapterForward(true, layout, contentItemsCount = 3))
    }

    @Test
    fun `chapter stays ended when only the button is on screen`() {
        val layout = layoutInfo(totalItems = 4, FakeItem(3, 0, 1500))

        assertFalse(resolveCanScrollChapterForward(true, layout, contentItemsCount = 3))
    }

    @Test
    fun `without the button the list state decides on its own`() {
        val layout = layoutInfo(totalItems = 3, FakeItem(2, 0, 500))

        assertTrue(resolveCanScrollChapterForward(true, layout, contentItemsCount = 3))
        assertFalse(resolveCanScrollChapterForward(false, layout, contentItemsCount = 3))
    }

    @Test
    fun `web document ends with the next chapter link only when there is a next chapter`() {
        val html = "<html><head></head><body><p>Hello</p></body></html>"

        val withNext = buildInitialWebReaderHtml(html, readerCss = "", nextChapterLabel = "A < B")
        val withoutNext = buildInitialWebReaderHtml(html, readerCss = "")

        assertTrue(
            withNext.indexOf(WEB_READER_NEXT_CHAPTER_URL) in withNext.indexOf("Hello")..withNext.indexOf("</body>"),
        )
        assertTrue(withNext.contains(">A &lt; B</a></nav></body></html>"))
        assertFalse(withoutNext.contains(WEB_READER_NEXT_CHAPTER_URL))
    }

    @Test
    fun `web document without a body tag still gets the next chapter link at the end`() {
        val result = buildInitialWebReaderHtml("<p>Hello</p>", readerCss = "", nextChapterLabel = "Next")

        assertTrue(result.endsWith("</nav>"))
    }

    @Test
    fun `web button uses the theme colors over an opaque base`() {
        val colors = AuroraColors.Dark.copy(accent = Color(0xFF102030), background = Color(0xFF010203))

        val css = buildWebReaderNextChapterButtonCss(colors, AuroraHeroCtaMode.Aurora)

        assertTrue(css.contains("rgba(16,32,48,0.28)"))
        assertTrue(css.contains(",rgba(1,2,3,1.0) !important;"))
    }

    @Test
    fun `web progress ignores the height of the next chapter link`() {
        val withLink = resolveWebViewChapterHeightPx(1096, trailingControlsCssPx = 96, scale = 3f)
        val withoutLink = resolveWebViewChapterHeightPx(1000, trailingControlsCssPx = 0, scale = 3f)

        assertEquals(withoutLink, withLink)
        assertEquals(0, resolveWebViewChapterHeightPx(50, trailingControlsCssPx = 96, scale = 3f))
    }

    /** 1000 px viewport whose last 20 px are bottom content padding. */
    private fun layoutInfo(totalItems: Int, vararg items: LazyListItemInfo) = object : LazyListLayoutInfo {
        override val visibleItemsInfo = items.toList()
        override val viewportStartOffset = 0
        override val viewportEndOffset = 1000
        override val totalItemsCount = totalItems
        override val afterContentPadding = 20
    }

    private class FakeItem(
        override val index: Int,
        override val offset: Int,
        override val size: Int,
    ) : LazyListItemInfo {
        override val key: Any = index
    }
}
