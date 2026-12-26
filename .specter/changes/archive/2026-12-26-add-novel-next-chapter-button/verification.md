# Verification: add-novel-next-chapter-button

## Verdict
PASS

Checked on a Galaxy S24 Ultra: 1.2 and 1.3 on build 381, the rest on build 382. After the restyle (1.5), appearance and tap were checked again on build 383 in rich native and WebView.

| Scenario | Rich native | Plain native | WebView |
|---|---|---|---|
| Button visible at the end, tap opens the next chapter | Pass | Pass | Pass |
| Nothing shown on the last chapter | Pass | Not run | Pass |
| Unread chapter is marked as read at the end | Pass | Not run | Pass |

Book mode shows no button, as scoped. `NovelReaderNextChapterButtonTest` passes 10 of 10.

## WARNING
- [correctness] The final reader test run (596 tests) had 4 failures: 2 in `NovelReaderScreenModelTest` and 2 in `NovelReaderStatusBarExitRegressionTest`. An earlier run had 1 in `NovelReaderNativeReflowTest`. All three classes also fail on `develop`; the last two are flaky there.
- [correctness] Outside this change: opening the reader settings sheet over a WebView chapter crashes the app. It also happens on `develop`. The likely cause is the window blur added in `9d43193b1`.

## SUGGESTION
- [correctness] Outside this change: book mode testing found text selection bugs, most of them also in normal scroll mode. They are recorded in the backlog entry `validate-book-mode-text-selection`.
- [completeness] The two "Not run" cells share their code with the rich renderer and were not repeated on the phone.
- [correctness] The restyled button was seen only with the dark theme and a dark reader background; light combinations were not checked on the phone.
