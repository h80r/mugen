# Design: App-Wide Blur

## Diagnosis
The app blurs in two unrelated ways:

- **Window blur** (`FLAG_BLUR_BEHIND`, `setBackgroundBlurRadius`): the system blurs whatever is behind a dialog's window. It depends on the device's cross-window blur support, and does nothing, silently, without it.
- **In-app blur** (Haze, built on `RenderEffect`): the app blurs its own content. Needs API 31+ only.

Evidence that the first is what fails:
- On the S24 Ultra, covers scrolling behind the navigation bar (Haze) **are** blurred, while no panel or dialog is.
- "Reduzir transparência e desfoque" is off on that device, so it is not the cause.
- It worked on a Pixel 6, and a Samsung developer forum thread reports One UI lacking cross-window blur, naming the S24 Ultra.

Confirmed on the S24 Ultra (SM-S928B, API 37), with the library filter panel open (task 1.1):
- `dumpsys window` reports `mBlurEnabled=false`, the value behind `isCrossWindowBlurEnabled`, although the panel's window requests `blurBehindRadius=44`. The prototype build logged `isCrossWindowBlurEnabled` from inside the app as `false` too (task 1.2).
- Battery saver is off and `disable_window_blurs` is unset, so neither explains it.
- The build tested (0.72.81, 2026-09-01) predates the support check in `TabbedDialog`, which is why that panel was see-through instead of solid.

## What uses window blur today
Checks for support, so it turns solid without it:
- `AuroraReaderSheet` (manga reader settings, chapter list, reading mode, orientation, novel highlights, quick AI translation, translation batch), `ReaderPageActionsDialog`, `FinalePlate`
- `GoogleTranslationDialog`, `NovelImageActionsDialog`, `NovelTextColorPickerSheet`
- `TabbedDialog` (library filters and similar), `AuroraBlurBehindDialog` in `WindowBlur.kt` (series dialogs), `AuroraNotes`, `NovelBookBuildDialog`, `LanguageFilterChip`, two sheets in `NovelScreen`, `DiscoveryPreviewSheet`, `HomeSearchBar`
- `HomeHubDiscoverySection` only reads the check to choose its colors

Does **not** check, so it turns see-through:
- `NovelReaderAuroraSheet` (reader settings, definition, translation)
- `AuroraFrostDialog`, the most used dialog in the app
- Own dialogs in `SettingsDiscoveryScreen` and `AiTranslationAuroraComponents`

Never had blur: `ReaderAppBars` and `ChapterNavigator` (manga), `NovelReaderTopBarPanel` and `NovelReaderBottomPanel` (novel). They are 90-95% opaque colors.

## Decision: blur the window underneath, from inside the app
Dialogs and sheets are separate windows above the activity. A shared component applies a blur `RenderEffect` to the root view of the window underneath while a panel is open. It:
- follows the reveal progress of sheets, and a short fade for centered dialogs;
- counts open panels, so closing one does not remove the blur another still needs, and always clears it on dispose;
- leaves no effect attached when nothing is open, so scrolling and reading pay nothing;
- exposes one answer to "is blur available", which also picks the container color and dim.

This needs no change to each screen's content, and looks the same on every device.

Rejected:
- **Only adding the missing support checks.** Fixes readability, but Samsung devices would never blur.
- **Window blur with in-app fallback.** Two code paths and two looks to maintain.
- **Haze in every dialog.** Each screen would have to pass its content as a source, and Haze cannot read the manga pages, which are native views outside Compose.

Prototype result on the S24 Ultra (task 1.2): the screen behind was blurred, and sharp again after closing, for `AuroraFrostDialog` over settings, `NovelReaderAuroraSheet` over native text and over a WebView, and the manga settings sheet over a long strip (temporary wiring, not kept). The target is the `rootView` of `LocalView` read outside the `Dialog`, which is the decor view of the window underneath, so the manga pages keep their own effects.

## Special cases
- **Dialog over dialog:** the lower one is its own window, so it must be blurred too, not just the activity.
- **Video player:** the video is drawn on its own surface, which a `RenderEffect` may not affect. Where it does not, use the opaque fallback. Outcome (task 3.5): the player draws its own sheets inside its window and opens none of the migrated panels today. `PlayerActivity` turns the blur policy off for everything it hosts, so any panel added there is opaque. This follows from the code; it was not tried with a video playing.
- **Manga reader:** pages may already carry a `RenderEffect` (sharpening, binarization) or a layer paint (`ReaderActivity.kt:1682-1705`). Blur a parent view so those are not replaced.
- **Unavailable:** below API 31 and in E-Ink mode, use an opaque container plus dim. Battery saver follows the existing Haze policy (`shouldUseLiveBackdropBlur`).

## Reader menus
Only the strip behind the bars should blur, not the page. In novel the content is already a Haze source (`NovelReaderContentHost.kt:3593`), so the bars can use it. In manga the bars are in the `dialog_root` Compose view and the pages are in the native `viewer_container`, which Haze cannot capture; this needs a trial (task 4.2). If it costs scrolling smoothness, keep the current bars and report back to the user.

## Outcomes (group 4)
- **Manga bars kept (task 4.2):** `ReaderBarGlass.kt` draws the page container into a blurred `RenderNode` under each bar. Opening and closing the bars 8 times on the S24 Ultra, blur on / off (battery saver) / on: 7.1% / 6.4% / 6.5% janky frames, 90th percentile 13 / 9 / 11 ms.
- **Battery saver is now one live app-wide state** in `AuroraBlurPolicy.kt`. It used to be read once per call site, so an existing bar stayed translucent after its blur was gone.
- **Strength, chosen by the user on the device:** blur radius 12 dp (was 16), reader bars 55% (was 65%), panels 60% dark / 80% light (was 70% / 88%), frost dialogs 64-70% (was 74-80%).
- **Chapter navigator without blur** keeps the opacity from the user's own reader setting (90% by default) instead of being forced opaque. E-Ink is always opaque.

## Device checks (group 5, S24 Ultra, build 0.74.43 / 371)
- **Opened and blurred:** home source picker, library filters, manga reader settings and chapter list, novel reader settings, text color picker over the settings sheet, manga and novel reader bars, page slider, info pill, page actions, discovery hide options, text selection bar, definition panel. Sharp again after back; rotating with the novel sheet open closes it and leaves the page sharp.
- **Also opened and blurred (builds 371-373):** notes, language filter, book build, selected text translation, genre filter, discovery preview. Opened through a temporary probe with sample data, since removed: Google translation, image actions, finale plate, AI translation sheet.
- **Rotation with a panel open:** the library filters stay open and blurred both ways; the manga and novel settings sheets close and leave the reader sharp.
- **Battery saver:** novel and manga bars and the novel sheet are opaque. **E-Ink (monochrome):** library filters, manga and novel bars and the manga sheet are opaque.
- **Smoothness, novel settings sheet opened and closed 5 times, blur / saver / blur:** 5.9% / 3.5% / 6.6% janky frames, 90th percentile 9 / 8 / 14 ms.
- **Pixel or emulator (task 5.2):** not done, waived by the user.
- **Unit tests:** 13 fail (4 `core:subscaleview`, 4 `data`, 5 `app`) and one `app` test worker runs out of memory. The same 13 and the same out-of-memory error occur on `develop` (c80cf7972).
