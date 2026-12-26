# Delta for Reading Novel

## MODIFIED Requirements

### Requirement: Settings drawer has a blurred backdrop
The system SHALL blur the reader content behind the novel reader's settings, definition and translation panels on API 31+ regardless of cross-window blur support, and SHALL use opaque panels where blur is unavailable. (Previously: blur behind the settings drawer only, on devices that support window blur.)

#### Scenario: Blur applied without cross-window blur
- GIVEN a device on API 31 or later where `isCrossWindowBlurEnabled` is false
- WHEN a novel reader panel is opened
- THEN the reader content behind it is blurred

#### Scenario: Definition and translation panels are covered
- GIVEN the user selected text and asked for its definition or translation
- WHEN the panel opens
- THEN the page behind it is blurred like behind the settings panel

#### Scenario: No blur available
- GIVEN a device below API 31, E-Ink mode, or battery saver on
- WHEN a novel reader panel is opened
- THEN the panel is opaque and page text is not readable through it
