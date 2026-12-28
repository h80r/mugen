# More Section Navigation Specification

## Requirements

### Requirement: More tab top-level entries
The system SHALL present Mais as a search field, a shortcut grid (Histórico, Atualizações, Estatísticas, Citações), the Somente baixados and Modo incógnito tiles, and Configurações. A screen on the navigation bar is not repeated in the grid, and an optional tab that is off the bar is added to it.
Source: `app/src/main/java/eu/kanade/presentation/more/MoreScreenAurora.kt`.

#### Scenario: Default layout
- GIVEN the default navigation bar
- WHEN the user opens Mais
- THEN the grid shows Histórico, Atualizações, Estatísticas and Citações, followed by the two modes and Configurações

#### Scenario: Screen placed on the bar
- GIVEN the user switched Histórico on in the navigation bar
- WHEN they open Mais
- THEN Histórico is not in the grid

#### Scenario: Modes side by side
- GIVEN the text of both modes fits in half the width
- WHEN Mais renders
- THEN Somente baixados and Modo incógnito are on the same row, and tapping a tile switches that mode

#### Scenario: Large font
- GIVEN the text of a mode does not fit in half the width
- WHEN Mais renders
- THEN the tiles are stacked and no text is cut off

### Requirement: Settings grouped by usage domain
The system SHALL present Configurações as six expandable cards — Ler e assistir, Biblioteca, Aparência, Fontes e contas, Dados, App — that list the final screens, with no intermediate group screens.

#### Scenario: Closed card
- GIVEN the user opens Configurações
- WHEN a card is closed
- THEN it shows its name and a summary of its content

#### Scenario: One card at a time
- GIVEN the Biblioteca card is open
- WHEN the user opens Aparência
- THEN Biblioteca closes and Aparência lists its screens

#### Scenario: Return from a screen
- GIVEN the user opened Rastreadores from the Fontes e contas card
- WHEN they go back
- THEN that card is still open at the same position

#### Scenario: Tablet mode
- GIVEN the tablet interface is active
- WHEN the user picks a screen from a card
- THEN the cards stay in the left pane and the screen opens in the right one

### Requirement: Novel Reader settings split into tabs
The system SHALL present Novel settings as four tabs — Texto, Navegação, Acessibilidade e narração, Avançado.

#### Scenario: Texto tab
- GIVEN the user opens the Novel settings on Texto
- WHEN the tab renders
- THEN it contains typography, font, theme, text replacement and text selection options

#### Scenario: Nothing is lost
- GIVEN an option existed in the five-tab version
- WHEN the four-tab version ships
- THEN it is in exactly one of the four tabs, in Tradução e dicionário or in Tema e fontes

### Requirement: Advanced settings split into tabs
The system SHALL present Avançado as a single screen containing only network, background activity, databases, logs and debugging.

#### Scenario: Moved options
- GIVEN an option was in Avançado but belongs to another subject
- WHEN the user opens the screen for that subject
- THEN the option is there and no longer in Avançado

### Requirement: Tracking shortcut remains contextually accessible
The system SHALL keep a direct shortcut to tracker settings on the manga, anime and novel screens, in addition to Configurações → Fontes e contas → Rastreadores.

#### Scenario: Tracking is reachable both contextually and via Settings
- GIVEN a user is viewing a title's screen
- WHEN they tap the tracking button
- THEN they reach the same screen as Rastreadores in Configurações

### Requirement: No orphaned destinations
The system SHALL keep every destination that was reachable from Mais reachable after this reorganization, from Mais, the navigation bar, Títulos or Atualizações.

#### Scenario: Every pre-existing Settings screen has exactly one home
- GIVEN the pre-existing Settings and Player Settings screens
- WHEN the user navigates from Mais
- THEN each is reachable by exactly one path, excluding the deliberate tracking shortcut

#### Scenario: Moved destinations
- GIVEN Downloads, update errors, Categorias and Ajuda were listed in Mais
- WHEN the new structure ships
- THEN they are reachable from Títulos, Atualizações, Configurações → Biblioteca and Configurações → App → Sobre e ajuda

### Requirement: Citações is reachable from the More tab
The system SHALL present "Citações" as a direct navigation entry in the More tab, opening the saved-quotes list screen.

#### Scenario: Citações is reachable directly from the More tab
- GIVEN the user opens the More tab
- WHEN they look for the saved-quotes list
- THEN "Citações" is listed as a direct More-tab entry, opening the quotes list screen

### Requirement: General search in Mais
The system SHALL offer one search, at the top of Mais and in Configurações, that finds the screens reachable from Mais and every Settings option and sub-screen, and opens the place that contains the result.

#### Scenario: Search for a nested option
- GIVEN an option is inside a tab or sub-screen of Configurações
- WHEN the user searches for its name from Mais
- THEN it is listed, and tapping it opens the screen and tab that contain it

#### Scenario: Search for a screen outside Settings
- GIVEN the user searches for "Estatísticas" from Mais
- WHEN they tap the result
- THEN Estatísticas opens

### Requirement: One home per option
The system SHALL show each option on exactly one screen reachable from Mais, except the deliberate tracking shortcut on title screens.

#### Scenario: Option that used to be repeated
- GIVEN Categorias used to open from Mais and from three buttons in Biblioteca
- WHEN the user looks for it
- THEN it is only in Configurações → Biblioteca → Categorias

### Requirement: Settings moves keep saved values
The system SHALL keep the saved value of every option that changes place.

#### Scenario: Update with customized values
- GIVEN the user customized an option in the previous version
- WHEN the app updates and the option is on a new screen
- THEN it shows the same value

### Requirement: Translation settings share one screen
The system SHALL group AI translation, Google Translate, subtitle, title-card and selected-text translation, and dictionary settings in Tradução e dicionário.

#### Scenario: Find translation options
- GIVEN the user opens Configurações → Ler e assistir → Tradução e dicionário
- WHEN the screen renders
- THEN all those groups are available there and on no other Settings screen

### Requirement: Consistent Aurora look
The system SHALL render Mais, Configurações and every Settings screen with the Aurora components, colors and fonts used by the rest of the app, in light, dark, pure black and E-Ink.

#### Scenario: Screens with tabs
- GIVEN the user opens any screen with tabs reachable from Mais
- WHEN the tabs render
- THEN they use the same Aurora tab row as Histórico

#### Scenario: No remaining screen uses the legacy tab component
- GIVEN the codebase after this change
- WHEN a developer searches for the legacy `TabbedScreen(` component
- THEN there are no call sites

### Requirement: Two settings panes need room
With the tablet interface active, the system SHALL show Configurações in two panes only when the window is at least 600 dp wide.

#### Scenario: Forced on a phone
- GIVEN "Interface de tablet" is on "Sempre" on a phone in portrait
- WHEN the user opens Configurações
- THEN the screens use the full width, one at a time

### Requirement: Titles and bar labels fit
The system SHALL shrink a screen title or a navigation bar label that does not fit, before cutting it.

#### Scenario: Long title
- GIVEN the screen Erros de atualização da biblioteca on a phone
- WHEN it opens
- THEN the whole title is readable

#### Scenario: Six tabs
- GIVEN all six tabs are on the navigation bar
- WHEN the bar renders
- THEN "Atualizações" is readable in full

### Requirement: Search results follow the typing
The search in Mais SHALL replace its results in place while the user types, without freezing, and SHALL start each new search at the top of the list.

#### Scenario: Type and delete quickly
- GIVEN the search shows results
- WHEN the user deletes and types several letters in a row
- THEN the app keeps responding
- AND the first result of the new search is the first one on the screen
