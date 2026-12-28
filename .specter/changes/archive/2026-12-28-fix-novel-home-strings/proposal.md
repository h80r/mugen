# Proposal: Fix Home Hub Wording Issues (Unused Sources Label, Media-Aware Empty State)

## Intent
Two independent Home-hub strings are wrong. `aurora_open_source`, the old "quick source" button label, is mistranslated in Portuguese as "Código aberto" ("open source" as in source code), but the button no longer exists: 1b3bc738e replaced it with the search bar's source chip, which already reads "Selecionar fonte". The string is dead and should go. Separately, the empty-state welcome card on Home > Manga and Home > Novel says "Comece a assistir" ("Start watching"), which only makes sense for anime — manga and novel are read, not watched.

## Scope
- Remove the unused `aurora_open_source` string from every locale.
- Make the Home hub welcome/empty-state title and subtitle media-aware, so manga/novel show "read"-appropriate wording while anime keeps "watch"-appropriate wording.
- Out of scope: any other Home hub copy, the `aurora_browse_sources` CTA button label (unless it also needs a verb check as part of the same fix), and non-Home-hub occurrences of "assistir"/"watch" phrasing.

## Approach
Delete `aurora_open_source` from every `strings.xml` under `i18n-aniyomi/src/commonMain/moko-resources/`. For the empty-state strings, give `WelcomeSection` (`HomeHubScreenSections.kt`) a media-type parameter and either two new string keys (anime-specific vs. manga/novel-shared) or a single parameterized string, then thread the media type through from `AnimeHomeHub`/`MangaHomeHub`/`NovelHomeHub`.
