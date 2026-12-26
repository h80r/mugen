# Tasks

## 1. End-of-chapter button in scroll mode
- [x] 1.1 Add the "Next chapter" string to base and pt-BR ("Próximo capítulo"), or reuse an existing key with that exact meaning (reused `MR.strings.action_next_chapter`)
- [x] 1.2 Add the button after the last block in the native scroll `LazyColumn` (`app/src/main/java/eu/kanade/presentation/reader/novel/NovelReaderContentHost.kt:5680`), for both plain and rich blocks, calling `openNextChapterFromReader()`; render nothing when `nextChapterId` is null
- [x] 1.3 Keep the button out of the item count used for progress, near-end detection, swipe-to-next and TTS indices; cover this with a unit test
- [x] 1.4 Provide the same button at the end of the chapter in WebView scroll mode
- [x] 1.5 Restyle the button to match the app: reuse the title screen's Aurora button in native scroll, and mirror it in CSS for WebView

## 2. Verification
- [x] 2.1 The button opens the next chapter, is absent on the last chapter, and reading progress still reaches the end and marks the chapter as read
- [x] 2.2 While testing, try the scenarios in the backlog entry `validate-book-mode-text-selection` using a short novel; delete that entry if they pass, otherwise add the findings to it
