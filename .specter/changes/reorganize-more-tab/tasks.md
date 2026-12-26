# Tasks

## 1. Inventory first
- [ ] 1.1 List here every destination and switch reachable from Mais today, including debug-only entries, each with its new place. Do not start group 2 while any lacks one
- [ ] 1.2 Add a test that resolves the new Mais, Títulos and Atualizações entry points and fails if any listed destination is unreachable, for every bar configuration

## 2. New Mais layout
- [ ] 2.1 Model the Mais entries as data: a grid (Histórico, Atualizações, Estatísticas, Citações) and a list (Só baixados, Modo anônimo, Categorias, Configurações, Ajuda), built from the bar resolver
- [ ] 2.2 Handle bar customization: a grid entry already on the bar leaves the grid; Explorar and Fontes join it when switched off
- [ ] 2.3 Rebuild `app/src/main/java/eu/kanade/presentation/more/MoreScreenAurora.kt` with that model, with a grid that adapts to landscape, tablet mode and large font sizes
- [ ] 2.4 Keep the two debug-only update previews at the end of the list in debug builds

## 3. Downloads in Títulos
- [ ] 3.1 Expose a queue state covering anime, manga **and novel**; `MoreScreenModel` in `MoreTab.kt` currently ignores the novel queue
- [ ] 3.2 Show a Downloads icon with the pending count in the Títulos top bar while the queue is running or paused, opening `DownloadsTab`
- [ ] 3.3 Otherwise offer Downloads in the Títulos three-dot menu, in all three sections
- [ ] 3.4 Offer it on the empty-library screen too, which replaces the whole tab today (`AnimeLibraryTab.kt`, `isLibraryEmpty` branch)
- [ ] 3.5 Remove Downloads from Mais

## 4. Update errors in Atualizações
- [ ] 4.1 Show an icon with the error count in the Atualizações top bar while there are errors, opening `LibraryUpdateErrorScreen`
- [ ] 4.2 With no errors, offer the screen in the three-dot menu
- [ ] 4.3 Remove it from Mais, and check that update notifications still open it

## 5. Incognito stops all recording in the video player
- [ ] 5.1 In `app/src/main/java/eu/kanade/tachiyomi/ui/player/PlayerViewModel.kt`, drop the `|| hasTrackers` exception in `saveEpisodeProgress` (line 3149) and in `shouldTrack` (line 2958), so neither position nor "seen" is saved in incognito
- [ ] 5.2 Replace the cached `incognitoMode` (line 1816) with `shouldPauseHistory()` in completion and in `updateTrackEpisodeSeen` (line 3324). Library anime from an incognito extension will then be tracked, as manga and novels already are
- [ ] 5.3 Check that completion side effects (tracker update, delete after watching, activity stats) do not run in incognito
- [ ] 5.4 Test progress, seen, history and tracker updates with incognito on and off, **with and without a tracker linked**, plus the per-extension case for library and non-library anime

## 6. Explain Modo anônimo
- [ ] 6.1 Add an "i" next to Modo anônimo that opens a short explanation: history and progress are not saved and trackers are not updated, for manga, novel and video. It must have its own tap target and not flip the switch
- [ ] 6.2 Say that single extensions can be set to incognito, and that library titles are still recorded in that case
- [ ] 6.3 Add base and pt-BR strings

## 7. Verification
- [ ] 7.1 Reach every item from 1.1 on a device, with the default bar, with all tabs on and with all optional tabs off
- [ ] 7.2 Check both new icons appear and disappear with real downloads (including a novel) and a real update error
- [ ] 7.3 Watch an episode to the end in incognito with a tracker linked: position, seen mark, history and tracker all stay unchanged
