package eu.kanade.presentation.util

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class WindowBlurRequestsTest {

    private class Window

    private val applied = mutableListOf<Pair<Window, Float>>()
    private val blurs = WindowBlurRequests<Window> { window, radius -> applied += window to radius }
    private val activity = Window()

    private fun blurOf(window: Window) = applied.lastOrNull { it.first === window }?.second ?: 0f

    @Test
    fun `closing the only panel clears the blur`() {
        blurs.update(activity, "sheet", 40f)
        blurs.close(activity, "sheet")

        assertEquals(0f, blurOf(activity))
    }

    @Test
    fun `closing one panel keeps the blur another still needs`() {
        blurs.update(activity, "sheet", 40f)
        blurs.update(activity, "dialog", 40f)
        blurs.close(activity, "dialog")

        assertEquals(40f, blurOf(activity))
    }

    @Test
    fun `closing out of order clears the blur only after the last panel`() {
        blurs.update(activity, "first", 40f)
        blurs.update(activity, "second", 20f)

        blurs.close(activity, "first")
        assertEquals(20f, blurOf(activity))

        blurs.close(activity, "second")
        assertEquals(0f, blurOf(activity))
    }

    @Test
    fun `a dialog over a sheet blurs the sheet and leaves the activity blurred when closed`() {
        val sheet = Window()
        blurs.update(activity, "sheet", 40f)
        blurs.update(sheet, "dialog", 40f)
        assertEquals(40f, blurOf(sheet))

        blurs.close(sheet, "dialog")
        assertEquals(0f, blurOf(sheet))
        assertEquals(40f, blurOf(activity))
    }

    @Test
    fun `rotating with a panel open blurs the new window and clears the old one`() {
        val recreated = Window()
        blurs.update(activity, "sheet", 40f)
        blurs.update(recreated, "sheet after rotation", 40f)
        blurs.close(activity, "sheet")

        assertEquals(0f, blurOf(activity))
        assertEquals(40f, blurOf(recreated))
    }

    @Test
    fun `unchanged blur is not applied again`() {
        blurs.update(activity, "sheet", 40f)
        blurs.update(activity, "sheet", 40f)
        blurs.update(activity, "dialog", 10f)
        blurs.close(activity, "dialog")

        assertEquals(1, applied.size)
    }

    @Test
    fun `closing a panel that never blurred does nothing`() {
        blurs.close(activity, "sheet")

        assertEquals(emptyList<Pair<Window, Float>>(), applied)
    }
}
