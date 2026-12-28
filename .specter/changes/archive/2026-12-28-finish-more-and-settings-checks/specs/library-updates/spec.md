# Delta for Library Updates

## ADDED Requirements

### Requirement: Error notification opens the errors screen
The system SHALL open the library update errors when the user taps the update error notification, and SHALL offer the log file as a button on it.

#### Scenario: Tap the notification
- GIVEN an update of any media type failed for some titles
- WHEN the user taps the notification about it
- THEN Erros de atualização da biblioteca opens inside the app

#### Scenario: Open where the errors are
- GIVEN the tab used last has no errors and another one does
- WHEN the errors screen opens
- THEN it opens on a tab that has errors
