# Design: Launch Resume Card

## What to show
1. Take the newest history entry across anime, manga and novel, ignoring hidden media types. `resolveLatestHistoryContentTab()` in `HistoriesTab.kt` already does this comparison.
2. If that chapter or episode is not finished: **continue** it at the saved position.
3. If it is finished and a later unread one exists in reading order: **start** that one.
4. Otherwise show nothing. It does not fall back to an older title, since the card is about the last thing seen.

Manga and anime can use `GetNextChapters`/`GetNextEpisodes`. Novel has no equivalent interactor, so the resolver works on the chapter list from the repository, in the reader's order (`sortedByNovelReadingOrder()`), since novel sources disagree on listing the oldest or the newest first.

`openLatestHistoryEntry()` in `HistoriesTab.kt` always reopens the last chapter, even a finished one, so only its opening part is reused (including the external-player choice).

## When to show
- Only on a real cold start: not after rotation, process restoration, or returning from the background.
- Not when the app was opened by a notification, shortcut, link or search, since the user already chose where to go.
- After onboarding and app unlock. The 5 seconds start when the card becomes visible, not when the process starts.
- Not while global incognito is on, so the last title is not exposed. Confirmed with the user (task 1.1).
- It goes away if the user opens a title or another screen before the time is up.

## Presentation
- Only the cover, as the user preferred after seeing a version with title and text: a border colored by media type that empties counterclockwise, and an icon (history clock: continue; skip: start the next one). Monochrome E-Ink uses one border color.
- Holding the card pauses the time and shows a tooltip above it, such as "Continuar Cap. 3"; letting go does not open the title.
- The time pauses while the card is being touched or dragged.
- Sits above the bottom bar in portrait and clear of the side rail in landscape.
- E-Ink mode and disabled system animations: same 5 seconds without the continuous animation.
- Loading history must not delay the first frame. If it resolves late, the card simply appears later.
