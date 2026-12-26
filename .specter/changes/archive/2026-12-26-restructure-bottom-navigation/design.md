# Design: Main Navigation Bar

## Replacing NavStyle
`NavStyle` removes exactly one tab from a fixed list, so it cannot express "Histórico and Atualizações are both in Mais". It is replaced by four booleans and one pure resolver:

- Bar order: Títulos, Explorar, Histórico, Atualizações, Fontes, Mais, minus whatever is switched off
- Defaults: Explorar and Fontes on; Histórico and Atualizações off
- Tabs switched off are returned as an ordered list for Mais, so nothing can be on neither

Current readers of `NavStyle`: `HomeScreen.kt` (tab order, rail, bar, transitions, coach marks), `HomeHubTab.kt:799`, `HistoriesTab.kt`, `UpdatesTab.kt` and `MangaLibraryTab.kt` (`fromMore`), `MoreTab.kt`, `SettingsAppearanceScreen.kt:317`, `Navigator.kt:72` and `NavigationOptionsMigration.kt`.

`HomeHubTab.kt:799` pushes the single "more" tab. With a list there is no single one, so it must target the specific screen it means (today, by default, Histórico).

## Migration of saved choices
- **Bar style:** only an explicitly saved value is migrated. The tab that was moved to Mais becomes off and the others on. `MOVE_MANGA_TO_MORE` cannot be kept, since Títulos is now fixed, and gets the new defaults. With nothing saved, the new defaults apply.
- **Start screen:** saved Anime, Mangá and Biblioteca become Títulos, and Anime/Mangá also set the new media-type setting. Other saved values are kept. With nothing saved, the default becomes Títulos.

## Which media type Títulos opens on
- Applied once per cold start. After that, the section the user left is kept, as today.
- "Último visto" uses the newest history entry across the three media types, which `resolveLatestHistoryContentTab()` in `HistoriesTab.kt` already computes, honoring hidden sections. With no history it falls back to Mangá.
- If the chosen type is hidden, the first visible one opens.
- Explicit routes (shortcuts, library search, deep links) win over the setting.
- `libraryLastSection` stays: `MainActivity.kt:856` uses it to choose the type for untyped searches.

## Rail vs. bar
`useNavigationRail` (`HomeScreen.kt:219`) becomes "is landscape". `isTabletUi()` keeps driving two-pane layouts, sheets and card sizes.

A phone in landscape has little height and the rail can hold six items, so it must fit or scroll. Screens that reserve space for the floating bottom bar must use the real host padding rather than assume the bar exists.

Rejected: a setting to force the position. The user chose orientation only.
