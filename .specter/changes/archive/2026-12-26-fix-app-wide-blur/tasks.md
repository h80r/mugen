# Tasks

## 1. Confirm and prove the approach
- [x] 1.1 Log `isCrossWindowBlurEnabled` on the S24 Ultra or Z Fold with a panel open. If it is `true`, stop and revisit `design.md`
- [x] 1.2 Prototype the shared component on `AuroraFrostDialog` and `NovelReaderAuroraSheet`, and check on the same device that the screen behind is blurred, including with a WebView and with manga pages

## 2. Shared component
- [x] 2.1 Build it in `app/src/main/java/eu/kanade/presentation/util/WindowBlur.kt`: target window, reveal progress, count of open panels, cleanup on dispose
- [x] 2.2 Replace `resolveSupportsBlurBehind` with a policy that ignores cross-window support (API 31+, not E-Ink, not low-RAM, no battery saver), aligned with `shouldUseLiveBackdropBlur`; update `WindowBlurPolicyTest.kt`
- [x] 2.3 Unit-test the open-panel count: nested panels, closing out of order, rotation while open
- [x] 2.4 Move container color and dim for "blur" and "no blur" into one place

## 3. Migrate panels and dialogs
- [x] 3.1 `NovelReaderAuroraSheet`, `AuroraFrostDialog`, `SettingsDiscoveryScreen` and `AiTranslationAuroraComponents` (see-through today)
- [x] 3.2 Reader: `AuroraReaderSheet`, `ReaderPageActionsDialog`, `FinalePlate`, `GoogleTranslationDialog`, `NovelImageActionsDialog`, `NovelTextColorPickerSheet`
- [x] 3.3 Rest of the app: `TabbedDialog`, `AuroraBlurBehindDialog`, `AuroraNotes`, `NovelBookBuildDialog`, `LanguageFilterChip`, `NovelScreen` (two sheets), `DiscoveryPreviewSheet`, `HomeSearchBar`, and the colors in `HomeHubDiscoverySection`
- [x] 3.4 Handle a dialog opened over another dialog or sheet
- [x] 3.5 Check panels opened over the video player, and use the opaque fallback where the video is not blurred
- [x] 3.6 Confirm no use of `FLAG_BLUR_BEHIND`, `blurBehindRadius` or `setBackgroundBlurRadius` remains

## 4. Reader menus
- [x] 4.1 Novel: blur behind `NovelReaderTopBarPanel.kt` and `NovelReaderBottomPanel.kt` using the existing Haze source, and check `NovelSelectedTextActionConsole.kt`, which already uses it
- [x] 4.2 Manga: try blurring the page strip behind `ReaderAppBars.kt` and `ChapterNavigator.kt`; keep it only if scrolling and page turns stay smooth, otherwise report to the user
- [x] 4.3 Novel: same blur behind the page slider (`NovelReaderProgressUi.kt`) and the time remaining / word count pill (`NovelReaderInfoOverlay.kt`), requested by the user during testing
- [x] 4.4 Keep the menus opaque in E-Ink mode and wherever blur is unavailable

## 5. Verification
- [x] 5.1 On the S24 Ultra or Z Fold, open every component in groups 3 and 4 and confirm the blur, and that it clears on close, on back, and on rotation
- [x] 5.2 Repeat a sample on a Pixel or emulator, to confirm nothing regressed where it used to work (**not run**: waived by the user on 2026-12-26, no such device available)
- [x] 5.3 With battery saver on and in E-Ink mode, confirm panels are opaque and readable
- [x] 5.4 Check that opening and closing panels is smooth over a long manga strip and a long novel chapter
