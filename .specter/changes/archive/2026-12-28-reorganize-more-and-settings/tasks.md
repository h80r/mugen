# Tasks

## 1. Inventory
- [x] 1.1 Write `inventory.md`: every screen, tab, option, button and dialog reachable from Mais, at every level, with its key, current place and new place
- [x] 1.2 Get the user's approval of `inventory.md`, above all its "Decisions to review", and apply the corrections. Change no code before this

## 2. Safety net
- [x] 2.1 Keep the approved inventory in a form tests can read, and add a test that fails if any option in the code is missing from it
- [x] 2.2 Add a reachability test: every destination and option is found exactly once from Mais, Títulos, Atualizações or the bar, for every bar configuration (extend `SettingsNavigationParityTest.kt`)
- [x] 2.3 Add a search test: every option and sub-screen is indexed. Cosméticos, E-ink, Tradutor de IA, Sobre, custom buttons and the player editor are not indexed today

## 3. New Mais
- [x] 3.1 Finish the Mais data model (`MoreLayout.kt`, drafted with its test) for the grid, modes and Configurações, built from the bar resolver
- [x] 3.2 Rebuild `MoreScreenAurora.kt`: shortcut grid, mode tiles side by side and Configurações, adapting to landscape, tablet mode and large fonts. Keep Categorias, Ajuda, Downloads and update errors listed until their new home exists
- [x] 3.3 Put the general search at the top of Mais and make it find screens outside Settings
- [x] 3.4 Add the "i" on Modo incógnito: history and progress are not saved and trackers are not updated, for manga, novel and video; single extensions can also be set to incognito, and library titles are still recorded in that case. Base and pt-BR strings
- [x] 3.5 Take screenshots in light, dark, pure black and E-Ink, next to Títulos and Histórico, and get the user's approval of the look

## 4. Downloads and update errors
- [x] 4.1 Expose a queue state covering anime, manga **and novel**; `MoreScreenModel` in `MoreTab.kt` ignores the novel queue
- [x] 4.2 Show a Downloads icon with the pending count in the Títulos top bar while the queue is running or paused; otherwise offer Downloads in the three-dot menu, in all three sections
- [x] 4.3 Offer Downloads on the empty-library screen too (`AnimeLibraryTab.kt`, `isLibraryEmpty` branch)
- [x] 4.4 Show an icon with the error count in the Atualizações top bar while there are errors; otherwise offer the screen in the three-dot menu
- [x] 4.5 Remove both from Mais, and check that download and update notifications still open the right screen

## 5. Settings in cards
- [x] 5.1 Model the six cards as data and build the expandable card from existing Aurora pieces, with one open at a time and its state kept when returning
- [x] 5.2 Replace the Settings root, listing the current screens under their new cards, and remove the four group screens
- [x] 5.3 Adapt the two-pane layout used in tablet mode (`SettingsScreen.kt`)
- [x] 5.4 Update every link that opens a Settings screen from elsewhere, including the tracking shortcut and the onboarding
- [x] 5.5 Take screenshots in the four themes, on phone and tablet, and get the user's approval of the look

## 6. Move the options
Follow `inventory.md`. After each task the tests from group 2 must pass.
- [x] 6.1 Ler e assistir: Tradução e dicionário, with the AI translator, Google Translate, subtitles, title cards, selected text, and the dictionary with its import and history
- [x] 6.2 Ler e assistir: Mangá in four tabs, with the options from Avançado, including data saver
- [x] 6.3 Ler e assistir: Novel in four tabs
- [x] 6.4 Ler e assistir: Vídeo in five parts, keeping the settings opened from inside the player working
- [x] 6.5 Biblioteca: Categorias with its options and default categories, dropping the repeated links and the entry in Mais
- [x] 6.6 Biblioteca: Conteúdo, and Atualização automática with pacing and cover refresh, dropping the pacing entry in the Atualizações menu
- [x] 6.7 Biblioteca: Downloads with index invalidation, and Sugestões with "Para você", "Na página do título" and "Ajuste fino"
- [x] 6.8 Aparência: Tema e fontes (with E-Ink), Barra e tela Explorar, Telas de título and Cosméticos
- [x] 6.9 Remove the dead "Notificações de conquistas" option: its switch in `SettingsAppearanceScreen.kt`, `UiPreferences.showAchievementNotifications()`, and its strings in every locale
- [x] 6.10 Fontes e contas: Fontes e extensões, with the extension options from Avançado, and Rastreadores
- [x] 6.11 Dados: Backup e nuvem, Armazenamento, and Importar e exportar
- [x] 6.12 App: Idioma e geral, Privacidade e segurança, and Avançado as a single screen
- [x] 6.13 App: Sobre e ajuda, with the Ajuda link and a working back button in every navigation context (`AboutScreen.kt` hides it when `LocalBackPress` is null, as `HelpScreen.kt` does); remove Ajuda from Mais
- [x] 6.14 Replace the remaining legacy `TabbedScreen(` calls with `TabbedScreenAurora`, including `StorageTab.kt`, and delete the old component if nothing uses it
- [x] 6.15 Give the Anixart, Shikimori and AniList import screens and the dictionary history the same Aurora top bar and background, and update the backlog entry `audit-legacy-non-aurora-screens`

## 7. Incognito stops all recording in the player
- [x] 7.1 In `PlayerViewModel.kt`, drop the `|| hasTrackers` exception in `saveEpisodeProgress` (line 3149) and in `shouldTrack` (line 2958)
- [x] 7.2 Replace the cached `incognitoMode` (line 1816) with `shouldPauseHistory()` in completion and in `updateTrackEpisodeSeen` (line 3324). Library anime from an incognito extension will then be tracked, as manga and novels are
- [x] 7.3 Check that completion side effects (tracker update, delete after watching, activity stats) do not run in incognito
- [x] 7.4 Test progress, seen, history and tracker updates with incognito on and off, with and without a tracker linked, plus the per-extension case for library and non-library anime

## 8. Names and descriptions
- [x] 8.1 List the names and descriptions that do not explain the option, with a proposed text, and get the user's approval
- [x] 8.2 Apply the approved texts in base and pt-BR

## 9. Verification
- [x] 9.1 Open every item in `inventory.md` from its new place on a device, with the default bar, with all tabs on and with all optional tabs off
- [x] 9.2 Search for options from each card and for screens outside Settings, and confirm the result opens the right place
- [x] 9.3 Update from the previous version with customized values and restore an old backup; confirm the values are kept — device run waived by the user on 2026-12-28; checked in code only: the preference keys are the same as on `develop`, except the approved removal of `show_achievement_notifications`
- [x] 9.4 Check phone and tablet mode in both orientations, large fonts, and compare the look with Títulos, Histórico and Explorar in light, dark, pure black and E-Ink
- [x] 9.5 Check the Downloads and error icons with real downloads (including a novel) and a real update error
- [ ] 9.6 Watch an episode to the end in incognito with a tracker linked: position, seen mark, history and tracker stay unchanged — left for later at the user's request, see `.specter/backlog/finish-more-and-settings-checks.md`
