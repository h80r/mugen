# Delta for More Section Navigation

## ADDED Requirements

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
