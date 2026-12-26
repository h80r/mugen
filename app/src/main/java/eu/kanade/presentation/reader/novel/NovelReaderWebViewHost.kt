package eu.kanade.presentation.reader.novel

import android.content.Context
import android.graphics.Rect
import android.os.SystemClock
import android.view.ActionMode
import android.view.GestureDetector
import android.view.Menu
import android.view.MenuItem
import android.view.MotionEvent
import android.view.View
import android.webkit.WebView
import eu.kanade.tachiyomi.ui.reader.novel.NovelSelectedTextSelection
import eu.kanade.tachiyomi.ui.reader.novel.SelectedTextAction
import tachiyomi.i18n.aniyomi.AYMR

class NovelReaderWebView(context: Context) : WebView(context) {
    var localSelection: NovelSelectedTextSelection? = null
    var onSelectedTextSelectionChanged: ((NovelSelectedTextSelection?) -> Unit)? = null
    var isExecutingAction = false
    var isDictionaryEnabled = false
    var isTranslationEnabled = false

    /** Height, in CSS px, of reader controls appended after the chapter text; excluded from progress. */
    var trailingControlsCssPx = 0

    init {
        // Chromium shows selection drag handles only for a focusable WebView: with this view
        // unfocusable, long-press produced the word menu but never the drag handles.
        // focusableInTouchMode stays off so taps do not steal key/input focus from the reader.
        isFocusable = true
        isFocusableInTouchMode = false
    }

    override fun startActionMode(callback: ActionMode.Callback?, type: Int): ActionMode? {
        // Returning null suppresses Android's floating contextual toolbar while leaving the DOM
        // range and WebView's native selection handles intact for the Aurora console.
        return null
    }

    private fun addReaderSelectionActions(mode: ActionMode?, menu: Menu?) {
        if (menu == null) return
        val menuOrder = 100
        if (isDictionaryEnabled) {
            menu.add(
                Menu.NONE,
                MENU_ID_DICTIONARY,
                menuOrder,
                context.getString(AYMR.strings.novel_reader_text_selection_action_dictionary.resourceId),
            )
        }
        if (isTranslationEnabled) {
            menu.add(
                Menu.NONE,
                MENU_ID_TRANSLATION,
                menuOrder + 1,
                context.getString(AYMR.strings.novel_reader_text_selection_action_translate.resourceId),
            )
        }
        if (localSelection?.selectionAnchor != null) {
            menu.add(
                Menu.NONE,
                MENU_ID_HIGHLIGHT,
                menuOrder + 2,
                context.getString(AYMR.strings.novel_highlight_action_save.resourceId),
            )
        }
    }

    private fun handleReaderSelectionAction(item: MenuItem?, mode: ActionMode?): Boolean {
        if (item == null) return false
        val selection = localSelection ?: return false
        when (item.itemId) {
            MENU_ID_DICTIONARY -> {
                isExecutingAction = true
                onSelectedTextSelectionChanged?.invoke(
                    selection.copy(triggerAction = SelectedTextAction.DICTIONARY),
                )
                mode?.finish()
                return true
            }
            MENU_ID_TRANSLATION -> {
                isExecutingAction = true
                onSelectedTextSelectionChanged?.invoke(
                    selection.copy(triggerAction = SelectedTextAction.TRANSLATION),
                )
                mode?.finish()
                return true
            }
            MENU_ID_HIGHLIGHT -> {
                val callback = onSelectedTextSelectionChanged ?: return false
                isExecutingAction = true
                callback(selection.copy(triggerAction = SelectedTextAction.HIGHLIGHT))
                // Persistence, not a menu click, determines whether the operation succeeded.
                mode?.finish()
                return true
            }
        }
        return false
    }
}

internal fun GestureDetector.cancelPendingTap() {
    val now = SystemClock.uptimeMillis()
    val cancel = MotionEvent.obtain(now, now, MotionEvent.ACTION_CANCEL, 0f, 0f, 0)
    onTouchEvent(cancel)
    cancel.recycle()
}

fun createNovelReaderWebView(context: Context): WebView {
    return NovelReaderWebView(context)
}
