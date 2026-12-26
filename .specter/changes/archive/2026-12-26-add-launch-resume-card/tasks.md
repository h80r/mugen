# Tasks

## 1. Decide what to show
- [x] 1.1 Confirm with the user that the card stays hidden while Modo anônimo is on
- [x] 1.2 Write the pure resolver (continue, start next, or nothing) for the three media types, and unit-test: unfinished, finished with next, finished without next, next already read, no history, hidden media type, title removed from the database
- [x] 1.3 Connect it to the history and chapter/episode repositories off the main thread, honoring each title's reading order

## 2. Decide when to show
- [x] 2.1 Detect a cold start with no explicit destination in `MainActivity.kt` (`isLaunch`, line 191) and pass it to `HomeScreen` as a one-time signal
- [x] 2.2 Hold the card until onboarding and app unlock are done, and cancel it if the user navigates first
- [x] 2.3 Unit-test these rules

## 3. Card
- [x] 3.1 Build the card with cover, title, action text and draining line, in the Aurora style, with a TalkBack description that includes the action
- [x] 3.2 Add base and pt-BR strings for continue/start, chapter/episode, and items without a number
- [x] 3.3 Place it as an overlay in `HomeScreen.kt`, respecting the bottom bar, side rail and system insets, and without colliding with snackbars
- [x] 3.4 Dismiss after 5 seconds or by dragging sideways, pausing the time while it is touched
- [x] 3.5 Open the reader or player on tap, at the saved position when continuing, honoring the external-player setting
- [x] 3.6 Reduce the card to the cover, with the media type as border color, the border emptying counterclockwise as the timer, and an icon for continue or start (requested by the user on seeing it)
- [x] 3.7 Show a tooltip above the card on long press, saying the action and the number (requested by the user)
- [x] 3.8 Add a switch for the card in Configurações → Aparência, on by default (requested by the user)

## 4. Verification
- [x] 4.1 On a device, check continue and start for manga, novel and anime, and that nothing appears when there is no next one
- [x] 4.2 Check it does not appear on rotation, on returning from the background, or when opening from a notification or shortcut
- [x] 4.3 Check phone and tablet mode in both orientations, with app lock on and in E-Ink mode
