# Proposal: Restructure the Main Navigation Bar

## Intent
The bar's order, names and default screen do not match how the app is used. The library should come first and be the start screen, Home is really a discovery screen, and Atualizações does not need a permanent slot. The bar also follows tablet mode instead of orientation, so a phone in landscape loses height to a bottom bar and a tablet in portrait gets a side rail.

## Scope
- Default bar: Títulos, Explorar, Fontes, Mais, in that order.
- Rename Home to "Explorar" with the compass icon, and Navegar to "Fontes" with a different icon.
- Replace the "Estilo de navegação inferior" choice with one switch each for Explorar, Fontes, Histórico and Atualizações. Whatever is off the bar is listed in Mais. Títulos and Mais are always on the bar.
- Start on Títulos by default, and merge the Anime, Mangá and Biblioteca options of "Tela inicial" into "Títulos".
- Add a setting for the media type Títulos opens on: Último visto, Anime, Mangá (default) or Novel.
- Landscape uses the side rail and portrait the bottom bar, on any device.
- Out of scope: the content of the Home hub and Browse screens, the layout of Mais (`reorganize-more-tab`) and where these settings finally live (`reorganize-settings`).

## Approach
Replace the single-choice `NavStyle` enum with a pure function that turns the four switches into "tabs on the bar" and "tabs in Mais", used everywhere `NavStyle` is read today. Decide rail vs. bar from orientation alone, leaving `isTabletUi()` for screen layouts. See `design.md`.
