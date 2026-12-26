# Delta for Library Updates

## ADDED Requirements

### Requirement: Update errors are reached from Atualizações
The system SHALL offer the update errors screen in Atualizações: as a top-bar icon with the error count while there are errors, and in the three-dot menu otherwise.

#### Scenario: Errors exist
- GIVEN three library entries failed to update
- WHEN the user opens Atualizações
- THEN an icon showing 3 is visible and opens the update errors screen

#### Scenario: No errors
- GIVEN there are no update errors
- WHEN the user opens Atualizações
- THEN no error icon is shown, and the screen is available in the three-dot menu
