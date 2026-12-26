# Delta for More Section Navigation

## ADDED Requirements

### Requirement: Every setting is findable by search
The system SHALL include every Settings option and sub-screen in Settings search, and open the screen that contains it.

#### Scenario: Search for a nested option
- GIVEN an option is inside a tab or sub-screen
- WHEN the user searches for its name in Configurações
- THEN it is listed, and tapping it opens its screen

### Requirement: Settings moves keep saved values
The system SHALL keep the saved value of every option that changes place in Settings.

#### Scenario: Update with customized values
- GIVEN the user customized an option in the previous version
- WHEN the app updates and the option is in a new screen
- THEN it shows the same value

### Requirement: Translation settings share one screen
The system SHALL group AI translation, Google Translate, subtitle translation, title-card translation and dictionary settings in Tradução e dicionário.

#### Scenario: Find translation options
- GIVEN the user opens Configurações → Tradução e dicionário
- WHEN the screen renders
- THEN all five groups are available there and on no other Settings screen

## MODIFIED Requirements

### Requirement: Settings grouped by usage domain
The system SHALL present a single Settings root with six titled sections — Ler e assistir, Biblioteca, Aparência, Fontes e contas, Dados, App — listing their screens directly, with no intermediate group screens. (Previously: five domain groups, each a separate screen listing its members.)

#### Scenario: Reach a screen in one tap
- GIVEN the user opens Configurações
- WHEN they tap Rastreadores in the Fontes e contas section
- THEN the tracker settings open directly

#### Scenario: Section contents
- GIVEN the user opens Configurações
- WHEN the Ler e assistir section renders
- THEN it lists Mangá, Novel, Vídeo and Tradução e dicionário

### Requirement: Novel Reader settings split into tabs
The system SHALL present Novel settings as four tabs — Texto, Navegação, Acessibilidade e narração, Avançado. (Previously: five tabs, including Tradução.)

#### Scenario: Texto tab
- GIVEN the user opens Configurações → Novel → Texto
- WHEN the tab renders
- THEN it contains typography, font, theme, text replacement and text selection options

#### Scenario: Nothing is lost
- GIVEN an option existed in the five-tab version
- WHEN the four-tab version ships
- THEN it is in exactly one of the four tabs or in Tradução e dicionário

### Requirement: Advanced settings split into tabs
The system SHALL present Avançado as a single screen containing only network, background activity, databases, logs and debugging. (Previously: three tabs that also held incognito, haptics, reader, extension and data saver options.)

#### Scenario: Moved options
- GIVEN an option was in Avançado but belongs to another subject
- WHEN the user opens the screen for that subject
- THEN the option is there and no longer in Avançado

### Requirement: Tracking shortcut remains contextually accessible
The system SHALL keep a direct shortcut to tracker settings on the manga, anime and novel screens, in addition to Configurações → Rastreadores. (Previously: its home was Configurações → Conexões → Rastreamento.)

#### Scenario: Tracking is reachable both contextually and via Settings
- GIVEN a user is viewing a title's screen
- WHEN they tap the tracking button
- THEN they reach the same screen as Configurações → Rastreadores

### Requirement: Tabbed screens use consistent Aurora tab styling
The system SHALL render every tabbed screen reachable from Mais with the Aurora tab component used by Histórico. (Previously: the scenarios named Novel, Avançado and Armazenamento under their old paths.)

#### Scenario: Settings screens with tabs
- GIVEN the user opens any Settings screen that has tabs
- WHEN the tabs render
- THEN they use the same Aurora tab row as Histórico

#### Scenario: No remaining screen uses the legacy tab component
- GIVEN the codebase after this change
- WHEN a developer searches for the legacy `TabbedScreen(` component
- THEN there are no call sites
