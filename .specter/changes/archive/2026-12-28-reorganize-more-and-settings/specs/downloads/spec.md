# Delta for Downloads

## ADDED Requirements

### Requirement: Downloads are reached from Títulos
The system SHALL offer Downloads in Títulos: as a top-bar icon with the pending count while any anime, manga or novel download is queued, and in the three-dot menu otherwise.

#### Scenario: Active queue
- GIVEN only novel chapters are queued
- WHEN the user opens Títulos
- THEN the Downloads icon is shown with the pending count

#### Scenario: Paused queue
- GIVEN downloads are paused with items pending
- WHEN the user opens Títulos
- THEN the Downloads icon is still shown

#### Scenario: Empty queue
- GIVEN no downloads are queued
- WHEN the user opens the three-dot menu in Títulos
- THEN Downloads is listed

#### Scenario: Empty library
- GIVEN the library has no titles
- WHEN the user opens Títulos
- THEN Downloads is still reachable from that screen

#### Scenario: Queue opens where the downloads are
- GIVEN only manga chapters are queued
- WHEN the user opens Downloads
- THEN the Mangá tab is shown first
