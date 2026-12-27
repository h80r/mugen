# Delta for Library

## ADDED Requirements

### Requirement: Category swipe continues into the next media type
When swiping is configured to change categories, the system SHALL move to the adjacent media type once there is no further category in the swipe direction.

#### Scenario: Type without categories
- GIVEN "Deslizar troca de categorias" is on and the current media type has one or no categories
- WHEN the user swipes horizontally in Títulos
- THEN the adjacent visible media type is shown

#### Scenario: Past the last category
- GIVEN the setting is on and the user is on the last category of Mangá
- WHEN they swipe forward
- THEN the next visible media type opens on its first category

#### Scenario: Middle category
- GIVEN the setting is on and there is another category in the swipe direction
- WHEN the user swipes
- THEN only the category changes

### Requirement: Cover badges are fully visible
The system SHALL render library badges without clipping on standard cards, in both orientations and with tablet mode on or off.

#### Scenario: Tablet mode in portrait
- GIVEN tablet mode is active in portrait and an entry has downloaded and unread counts
- WHEN its standard card renders
- THEN both counts are fully readable and not cut by the cover or the card shape
