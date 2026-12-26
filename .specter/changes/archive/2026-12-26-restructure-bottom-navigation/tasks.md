# Tasks

## 1. Bar model and saved choices
- [x] 1.1 Add preferences for Explorar, Fontes, Histórico and Atualizações on the bar, and a pure resolver returning bar tabs and Mais tabs; unit-test all 16 combinations (every tab appears exactly once; Títulos and Mais always on the bar)
- [x] 1.2 Add a migration from `bottom_rail_nav_style` following `design.md`, with a test per old value and for "nothing saved"
- [x] 1.3 Switch every `NavStyle` reader listed in `design.md` to the resolver, then delete `NavStyle`; adapt `HomeScreenNavigationLogicTest.kt`
- [x] 1.4 Make Mais list every tab that is off the bar (`MoreScreenAurora.kt:116`, `MoreTab.kt:78`), and show a back button on those screens when opened from Mais
- [x] 1.5 Replace the "Estilo de navegação inferior" setting with the four switches in `SettingsAppearanceScreen.kt`

## 2. Names, icons and order
- [x] 2.1 Add a dedicated tab label "Explore"/"Explorar" and use it for the Home tab, and label the Browse tab "Sources"/"Fontes"; add base and pt-BR strings without changing shared keys used elsewhere with another meaning
- [x] 2.2 Give Explorar the compass icon and Fontes a new one, including the animated tab icons
- [x] 2.3 Update other places that name these tabs: start-screen options, tutorial tips, settings summaries
- [x] 2.4 Check that guided-tour coach marks still find their target tab, on the bar or in Mais (`HomeScreen.kt:244-257`)

## 3. Start screen and default media type
- [x] 3.1 Reduce `StartScreen` to Títulos, Explorar, Atualizações, Histórico and Fontes, defaulting to Títulos, and migrate saved values per `design.md`, with tests
- [x] 3.2 Add the "Tipo ao abrir Títulos" preference (Último visto, Anime, Mangá, Novel; default Mangá) and a pure resolver covering hidden types and empty history, with tests
- [x] 3.3 Use it for the initial section in `AnimeLibraryTab.kt:365-381` on cold start only, keeping explicit routes ahead of it
- [x] 3.4 Show the setting in Configurações > Biblioteca
- [x] 3.5 Check the back button: from any tab it returns to the start screen, and from there it leaves the app

## 4. Bar position follows orientation
- [x] 4.1 Base `useNavigationRail` (`HomeScreen.kt:219`) on orientation, for both the Aurora and the classic styles
- [x] 4.2 Make the rail usable in phone landscape with up to six items, respecting the camera cutout and gesture bar
- [x] 4.3 Remove assumptions that the bottom bar is present or absent by tablet mode: snackbars, bottom paddings, immersive mode, coach marks
- [x] 4.4 Keep the selected tab, scroll position and open screens when rotating

## 5. Verification
- [x] 5.1 Check phone and tablet mode in both orientations, with the default bar and with all tabs on, including the E-Ink profile
- [x] 5.2 Update from a version with saved "Tela inicial" and bar style values and confirm the migration result
- [x] 5.3 Try each value of the default media type, including with that type hidden
