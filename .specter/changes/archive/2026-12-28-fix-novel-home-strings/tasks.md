# Tasks

## 1. Remove the unused "Código aberto" string
- [x] 1.1 Delete `aurora_open_source` from every locale's `strings.xml` in `i18n-aniyomi/src/commonMain/moko-resources/` — no code has used it since 1b3bc738e replaced the quick-source button with the search bar's source chip, which reads "Selecionar fonte"

## 2. Media-aware Home hub empty-state wording
**Branch:** `fix/home-empty-state-wording`
- [x] 2.1 Add `aurora_welcome_title_reading` in every locale that translates `aurora_welcome_title`, keeping the existing key for anime; `aurora_welcome_subtitle` ("Add sources and find something interesting") names no verb, so all sections keep sharing it
- [x] 2.2 Give `WelcomeSection` (`app/src/main/java/eu/kanade/tachiyomi/ui/home/HomeHubScreenSections.kt:1187, called at :814`) a parameter to select between the anime wording and the new reading wording
- [x] 2.3 Thread the parameter from `AnimeHomeHub` (watch wording), `MangaHomeHub`, and `NovelHomeHub` (both read wording) call sites (same file, lines 140, 273 and 420)
- [x] 2.4 Manually verify: Home > Manga and Home > Novel empty states say "ler"/read-appropriate wording; Home > Anime is unchanged
