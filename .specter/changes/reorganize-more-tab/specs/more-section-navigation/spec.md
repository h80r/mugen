# Delta for More Section Navigation

## MODIFIED Requirements

### Requirement: More tab top-level entries
The system SHALL present the Mais tab as a shortcut grid (Histórico, Atualizações, Estatísticas, Citações) followed by a list (Só baixados, Modo anônimo, Categorias, Configurações, Ajuda). A screen on the navigation bar is not repeated in the grid, and an optional tab that is off the bar is added to it. (Previously: nine flat entries including Conquistas, Tesouraria, Fila de downloads and Erros de atualização.)
Source: `app/src/main/java/eu/kanade/presentation/more/MoreScreenAurora.kt`.

#### Scenario: Default layout
- GIVEN the default navigation bar
- WHEN the user opens Mais
- THEN the grid shows Histórico, Atualizações, Estatísticas and Citações, and the list shows Só baixados, Modo anônimo, Categorias, Configurações and Ajuda

#### Scenario: Screen placed on the bar
- GIVEN the user switched Histórico on in the navigation bar
- WHEN they open Mais
- THEN Histórico is not in the grid

#### Scenario: Screens with a Settings home are not duplicated at the More-tab root
- GIVEN a screen has its home inside Configurações
- WHEN the user views Mais
- THEN it is not listed there as a separate entry

### Requirement: No orphaned destinations
The system SHALL keep every destination that was reachable from Mais reachable after this reorganization, from Mais, the navigation bar, Títulos or Atualizações. (Previously: every non-Settings destination had to stay in the Mais root.)

#### Scenario: Every pre-existing Settings screen has exactly one home
- GIVEN the pre-existing Settings and Player Settings screens
- WHEN the user navigates from Mais
- THEN each is reachable by exactly one path, excluding the deliberate tracking shortcut

#### Scenario: Moved destinations
- GIVEN Downloads and update errors were reachable from Mais
- WHEN the new structure ships
- THEN Downloads is reachable from Títulos and update errors from Atualizações, at any time
