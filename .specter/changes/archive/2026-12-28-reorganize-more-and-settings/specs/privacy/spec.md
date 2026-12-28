# Delta for Privacy

## ADDED Requirements

### Requirement: Incognito stops all recording
While global incognito is on, the system SHALL NOT save history or progress, mark items as read or seen, or update trackers, equally for manga, novel and video, whether or not a tracker is linked.

#### Scenario: Video with a linked tracker
- GIVEN incognito is on and the anime has a tracker linked
- WHEN the user watches an episode to the end in the internal player
- THEN its position, seen mark and history are unchanged, and the tracker is not updated

#### Scenario: Same result across media
- GIVEN incognito is on
- WHEN the user finishes a manga chapter, a novel chapter or an episode
- THEN none of them is recorded

#### Scenario: Incognito extension with a library title
- GIVEN global incognito is off and only the title's extension is set to incognito
- WHEN the title is in the library
- THEN it is recorded and tracked normally, for all media types

### Requirement: Incognito explains itself
The system SHALL offer an information button next to Modo incógnito that explains what is not recorded, without changing the mode.

#### Scenario: Open the explanation
- GIVEN the user is in Mais
- WHEN they tap the "i" on Modo incógnito
- THEN an explanation is shown and the switch keeps its value
