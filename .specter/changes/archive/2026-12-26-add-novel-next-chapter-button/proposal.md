# Proposal: Add an End-of-Chapter Button to the Novel Reader

## Intent
In scroll mode a novel chapter simply ends: there is no visible way to continue to the next one without opening the menu or knowing the swipe gesture.

## Scope
- Add a "Próximo capítulo" button, in the style of the title screen's main button, after the last block in scroll mode, only when a next chapter exists.
- Out of scope: chapter names or a "previous" button at the end of the text; page, curl and BOOK modes; reader blur (`fix-app-wide-blur`).

## Approach
Append the button as a trailing element of the scroll content, reusing the existing `openNextChapterFromReader()` path. The native scroll reader derives progress, near-end detection and swipe-to-next from its item count (`nativeScrollItemsCount`), so the button must not count as content. All three scroll render paths get it: plain blocks, rich blocks and WebView.
