# Delta for Library

## ADDED Requirements

### Requirement: Default media type in Títulos
The system SHALL open Títulos on the media type set by the user on each cold start — Último visto, Anime, Mangá or Novel, defaulting to Mangá — and SHALL keep the last section used for the rest of the session.

#### Scenario: Fixed type
- GIVEN the setting is Novel and the user last used Anime
- WHEN the app is started again
- THEN Títulos opens on Novel

#### Scenario: Last seen
- GIVEN the setting is Último visto and the newest history entry is an anime episode
- WHEN the app is started
- THEN Títulos opens on Anime

#### Scenario: Chosen type is hidden
- GIVEN the chosen media type is hidden
- WHEN Títulos opens
- THEN the first visible media type is shown

#### Scenario: Switching tabs within a session
- GIVEN the user moved from Mangá to Novel in Títulos
- WHEN they visit another tab and return
- THEN Títulos is still on Novel
