# Delta for App Navigation

## ADDED Requirements

### Requirement: Main navigation bar
The system SHALL show Títulos, Explorar, Fontes and Mais on the main navigation bar by default, in that order, and SHALL let the user switch Explorar, Fontes, Histórico and Atualizações on or off individually.

#### Scenario: Default bar
- GIVEN a user who never customized the bar
- WHEN the app opens
- THEN the bar shows Títulos, Explorar, Fontes, Mais, and Histórico and Atualizações are listed in Mais

#### Scenario: Tab switched off
- GIVEN the user switches off any of the four optional tabs
- WHEN they open Mais
- THEN that screen is listed there

#### Scenario: Fixed tabs
- GIVEN the user opens the bar settings
- WHEN they look for Títulos and Mais
- THEN neither can be switched off

#### Scenario: Earlier customization is kept
- GIVEN the user had explicitly moved Atualizações to Mais in the old setting
- WHEN the app updates
- THEN Atualizações is off the bar and the other optional tabs are on it

### Requirement: Navigation position follows orientation
The system SHALL place main navigation at the side in landscape and at the bottom in portrait, on every device and regardless of tablet mode.

#### Scenario: Phone in landscape
- GIVEN a phone with tablet mode off
- WHEN it is rotated to landscape
- THEN navigation moves to the side and all its tabs are reachable

#### Scenario: Tablet in portrait
- GIVEN tablet mode is active
- WHEN the device is in portrait
- THEN navigation is at the bottom, and screens keep their tablet layout

### Requirement: Start screen
The system SHALL open on Títulos by default, and SHALL offer Títulos, Explorar, Atualizações, Histórico and Fontes as start screens.

#### Scenario: Saved media-specific start screen
- GIVEN the user had saved Mangá as the start screen
- WHEN the app updates
- THEN the app opens on Títulos, showing Mangá
